package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kivi.kivigalaxyapp.data.model.GalaxyPost
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GalaxyPostRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observePosts(userId: String): Flow<List<GalaxyPost>> = callbackFlow {
        val listener = firestore.collection("galaxyPosts").document(userId)
            .collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val posts = snapshot?.toObjects(GalaxyPost::class.java) ?: emptyList()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    suspend fun createPost(userId: String, post: GalaxyPost) {
        firestore.collection("galaxyPosts").document(userId)
            .collection("posts").document(post.id).set(post.copy(userId = userId)).await()
        
        // Increment post count in user profile
        val userRef = firestore.collection("users").document(userId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val currentCount = snapshot.getLong("postCount") ?: 0L
            transaction.update(userRef, "postCount", currentCount + 1)
        }.await()
    }
}
