package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.kivi.kivigalaxyapp.data.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedGalaxyRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    suspend fun createSharedGalaxy(
        inviteeId: String,
        inviteeName: String,
        galaxyName: String
    ): String {
        val currentUser = auth.currentUser ?: throw Exception("Not authenticated")
        val sharedGalaxyId = UUID.randomUUID().toString()
        val sharedGalaxy = SharedGalaxy(
            id = sharedGalaxyId,
            name = galaxyName,
            ownerIds = listOf(currentUser.uid, inviteeId),
            ownerNames = listOf(currentUser.displayName ?: "Unknown", inviteeName),
            inviteStatus = InviteStatus.PENDING
        )
        firestore.collection("sharedGalaxies")
            .document(sharedGalaxyId)
            .set(sharedGalaxy).await()

        val signal = Signal(
            id = UUID.randomUUID().toString(),
            type = SignalType.COLLABORATION_INVITE,
            fromUserId = currentUser.uid,
            fromUserName = currentUser.displayName ?: "Explorer",
            galaxyName = galaxyName,
            timestamp = System.currentTimeMillis()
        )
        firestore.collection("users").document(inviteeId)
            .collection("signals").document(signal.id).set(signal).await()

        return sharedGalaxyId
    }

    suspend fun acceptInvite(sharedGalaxyId: String) {
        firestore.collection("sharedGalaxies").document(sharedGalaxyId)
            .update("inviteStatus", InviteStatus.ACCEPTED.name).await()
    }

    fun observeSharedGalaxy(sharedGalaxyId: String): Flow<SharedGalaxy> = callbackFlow {
        val listener = firestore.collection("sharedGalaxies")
            .document(sharedGalaxyId)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                snap?.toObject(SharedGalaxy::class.java)?.let { trySend(it) }
            }
        awaitClose { listener.remove() }
    }

    suspend fun addElementToShared(sharedGalaxyId: String, element: GalaxyElement) {
        firestore.collection("sharedGalaxies")
            .document(sharedGalaxyId)
            .update("elements", FieldValue.arrayUnion(element)).await()
    }

    fun getMySharedGalaxies(): Flow<List<SharedGalaxy>> = callbackFlow {
        val userId = auth.currentUser?.uid ?: return@callbackFlow
        val listener = firestore.collection("sharedGalaxies")
            .whereArrayContains("ownerIds", userId)
            .whereEqualTo("inviteStatus", InviteStatus.ACCEPTED.name)
            .addSnapshotListener { snap, _ ->
                val galaxies = snap?.toObjects(SharedGalaxy::class.java) ?: emptyList()
                trySend(galaxies)
            }
        awaitClose { listener.remove() }
    }
}
