package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.kivi.kivigalaxyapp.data.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FollowRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val me get() = auth.currentUser?.uid ?: ""

    // ── FOLLOW ──────────────────────────────────────────────────────
    suspend fun follow(targetId: String): FollowResult {
        if (me.isBlank() || targetId.isBlank()) return FollowResult.NONE
        
        val batch = db.batch()

        batch.set(
            db.collection("users").document(me)
                .collection("following").document(targetId),
            mapOf(
                "userId" to targetId,
                "timestamp" to FieldValue.serverTimestamp(),
                "isMutual" to false
            )
        )
        batch.set(
            db.collection("users").document(targetId)
                .collection("followers").document(me),
            mapOf(
                "userId" to me,
                "timestamp" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            db.collection("users").document(me),
            "followingCount", FieldValue.increment(1)
        )
        batch.update(
            db.collection("users").document(targetId),
            "followerCount", FieldValue.increment(1)
        )
        batch.commit().await()

        // Check mutual
        val mutual = db.collection("users").document(targetId)
            .collection("following").document(me).get().await().exists()

        return if (mutual) {
            activateMutual(targetId)
            FollowResult.MUTUAL_FOLLOW
        } else {
            sendFollowSignal(targetId)
            FollowResult.FOLLOWING
        }
    }

    // ── UNFOLLOW ─────────────────────────────────────────────────────
    suspend fun unfollow(targetId: String) {
        if (me.isBlank() || targetId.isBlank()) return
        
        val batch = db.batch()
        batch.delete(
            db.collection("users").document(me)
                .collection("following").document(targetId)
        )
        batch.delete(
            db.collection("users").document(targetId)
                .collection("followers").document(me)
        )
        batch.update(
            db.collection("users").document(me),
            "followingCount", FieldValue.increment(-1)
        )
        batch.update(
            db.collection("users").document(targetId),
            "followerCount", FieldValue.increment(-1)
        )
        batch.commit().await()

        // Deactivate cluster if exists
        db.collection("galaxyClusters")
            .document(clusterId(me, targetId))
            .update("isActive", false).addOnFailureListener { /* ignore if not exist */ }
    }

    suspend fun toggleFollow(targetId: String) {
        val status = getStatus(targetId)
        if (status == FollowStatus.FOLLOWING || status == FollowStatus.MUTUAL) {
            unfollow(targetId)
        } else {
            follow(targetId)
        }
    }

    // ── STATUS ───────────────────────────────────────────────────────
    suspend fun getStatus(targetId: String): FollowStatus {
        if (me.isBlank() || targetId.isBlank()) return FollowStatus.NONE
        
        val iFollow = db.collection("users").document(me)
            .collection("following").document(targetId).get().await().exists()
        val theyFollow = db.collection("users").document(targetId)
            .collection("following").document(me).get().await().exists()
        return when {
            iFollow && theyFollow -> FollowStatus.MUTUAL
            iFollow -> FollowStatus.FOLLOWING
            theyFollow -> FollowStatus.FOLLOWER
            else -> FollowStatus.NONE
        }
    }

    fun observeFollowStatus(targetId: String): Flow<FollowStatus> = callbackFlow {
        if (me.isBlank() || targetId.isBlank()) {
            trySend(FollowStatus.NONE)
            close()
            return@callbackFlow
        }

        val myFollowingRef = db.collection("users").document(me).collection("following").document(targetId)
        val theirFollowingRef = db.collection("users").document(targetId).collection("following").document(me)

        var iFollow = false
        var theyFollow = false

        val updateStatus = {
            val status = when {
                iFollow && theyFollow -> FollowStatus.MUTUAL
                iFollow -> FollowStatus.FOLLOWING
                theyFollow -> FollowStatus.FOLLOWER
                else -> FollowStatus.NONE
            }
            trySend(status)
        }

        val l1 = myFollowingRef.addSnapshotListener { s, _ ->
            iFollow = s?.exists() == true
            updateStatus()
        }
        val l2 = theirFollowingRef.addSnapshotListener { s, _ ->
            theyFollow = s?.exists() == true
            updateStatus()
        }

        awaitClose {
            l1.remove()
            l2.remove()
        }
    }

    fun observeFollowingIds(): Flow<List<String>> {
        if (me.isBlank()) return flowOf(emptyList())
        
        return callbackFlow {
            val l = db.collection("users").document(me).collection("following")
                .addSnapshotListener { s, _ -> trySend(s?.documents?.map { it.id } ?: emptyList()) }
            awaitClose { l.remove() }
        }
    }

    fun observeMutualIds(): Flow<List<String>> {
        if (me.isBlank()) return flowOf(emptyList())
        
        return callbackFlow {
            val l = db.collection("users").document(me).collection("following")
                .whereEqualTo("isMutual", true)
                .addSnapshotListener { s, _ -> trySend(s?.documents?.map { it.id } ?: emptyList()) }
            awaitClose { l.remove() }
        }
    }

    // ── PRIVATE HELPERS ──────────────────────────────────────────────
    private suspend fun activateMutual(otherId: String) {
        if (me.isBlank() || otherId.isBlank()) return
        val cid = clusterId(me, otherId)

        // Mark both as mutual in following collections
        db.collection("users").document(me)
            .collection("following").document(otherId)
            .update("isMutual", true).await()
        db.collection("users").document(otherId)
            .collection("following").document(me)
            .update("isMutual", true).await()

        // Fetch names for cluster doc
        val myDoc = db.collection("users").document(me).get().await()
        val otherDoc = db.collection("users").document(otherId).get().await()

        db.collection("galaxyClusters").document(cid).set(
            GalaxyCluster(
                id = cid,
                memberIds = listOf(me, otherId).sorted(),
                memberNames = listOf(
                    myDoc.getString("displayName") ?: "",
                    otherDoc.getString("displayName") ?: ""
                ),
                createdAt = System.currentTimeMillis(),
                isActive = true
            )
        ).await()
    }

    private suspend fun sendFollowSignal(targetId: String) {
        if (me.isBlank() || targetId.isBlank()) return
        val signal = Signal(
            id = UUID.randomUUID().toString(),
            type = SignalType.VISIT,
            fromUserId = me,
            fromUserName = auth.currentUser?.displayName ?: "",
            timestamp = System.currentTimeMillis()
        )
        db.collection("users").document(targetId)
            .collection("signals").document(signal.id).set(signal).await()
    }

    fun observeCluster(otherId: String): Flow<GalaxyCluster?> {
        if (me.isBlank() || otherId.isBlank()) return flowOf(null)
        
        return callbackFlow {
            val l = db.collection("galaxyClusters").document(clusterId(me, otherId))
                .addSnapshotListener { s, _ -> trySend(s?.toObject(GalaxyCluster::class.java)) }
            awaitClose { l.remove() }
        }
    }

    private fun clusterId(a: String, b: String) =
        listOf(a, b).sorted().joinToString("_")
}
