package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kivi.kivigalaxyapp.data.model.FeedItem
import com.kivi.kivigalaxyapp.util.MockDataGenerator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val me get() = auth.currentUser?.uid ?: ""

    // Observe current user's feed (populated by fan-out from followed users)
    fun observeFeed(): Flow<List<FeedItem>> = callbackFlow {
        val mockItems = MockDataGenerator.getMockFeedItems()
        trySend(mockItems)

        if (me.isBlank()) {
            // Keep the flow open but only with mock data if not logged in
            awaitClose { }
            return@callbackFlow
        }

        val l = db.collection("feeds").document(me).collection("items")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { s, e ->
                if (e != null) { 
                    // Don't close on error to keep mock data visible
                    return@addSnapshotListener 
                }
                val firestoreItems = s?.toObjects(FeedItem::class.java) ?: emptyList()
                trySend(mockItems + firestoreItems)
            }
        awaitClose { l.remove() }
    }.onStart { emit(MockDataGenerator.getMockFeedItems()) }

    // Observe shared cluster content (mutual follows only)
    fun observeClusterFeed(clusterId: String): Flow<List<FeedItem>> = callbackFlow {
        if (clusterId.isBlank()) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }
        
        val l = db.collection("galaxyClusters").document(clusterId)
            .collection("sharedContent")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { s, _ ->
                trySend(s?.toObjects(FeedItem::class.java) ?: emptyList())
            }
        awaitClose { l.remove() }
    }

    suspend fun fanOut(item: FeedItem) {
        if (me.isBlank()) return
        
        val followers = db.collection("users").document(me)
            .collection("followers").get().await().documents.map { it.id }
        val mutuals = db.collection("users").document(me)
            .collection("following").whereEqualTo("isMutual", true)
            .get().await().documents.map { it.id }

        // Write to each follower's /feeds/{followerId}/items/
        followers.chunked(450).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { fid ->
                batch.set(
                    db.collection("feeds").document(fid)
                        .collection("items").document(item.id),
                    item
                )
            }
            batch.commit().await()
        }

        // Write to each mutual cluster's sharedContent
        mutuals.forEach { mutualId ->
            val cid = listOf(me, mutualId).sorted().joinToString("_")
            db.collection("galaxyClusters").document(cid)
                .collection("sharedContent").document(item.id)
                .set(item.copy(isFromMutual = true)).await()
        }
    }
}
