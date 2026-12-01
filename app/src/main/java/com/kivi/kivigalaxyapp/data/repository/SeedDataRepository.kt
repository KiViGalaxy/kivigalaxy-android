package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.kivi.kivigalaxyapp.data.model.SeedData
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeedDataRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    suspend fun seedIfNeeded(currentUserId: String) {
        if (currentUserId.isBlank()) return
        
        // Check if the global feed is actually empty
        val globalFeedEmpty = try {
            db.collection("cosmicPosts").limit(1).get().await().isEmpty
        } catch (e: Exception) {
            true
        }

        if (!globalFeedEmpty) return 

        // Write dummy users
        SeedData.dummyUsers.forEach { user ->
            if (user.uid.isNotBlank()) {
                db.collection("users").document(user.uid).set(
                    mapOf(
                        "userId" to user.uid,
                        "displayName" to user.name,
                        "galaxyName" to user.galaxyName,
                        "energyPoints" to (50..900).random(),
                        "isPublic" to true,
                        "followerCount" to (10..500).random(),
                        "followingCount" to (5..200).random(),
                        "vibe" to listOf("Futuristic", "Cosmic", "Neon", "Minimal").random()
                    )
                ).await()
            }
        }

        // Write seed posts (Standard)
        SeedData.dummyPosts.forEach { post ->
            if (post.id.isNotBlank() && post.authorId.isNotBlank()) {
                db.collection("cosmicPosts").document(post.id).set(post).await()
                
                // Also write to author's galaxy feed
                db.collection("galaxies").document(post.authorId)
                    .collection("posts").document(post.id).set(post).await()
            }
        }

        // Write seed Pulse Signals (Stories)
        SeedData.dummyPulseSignals.forEach { pulse ->
            if (pulse.id.isNotBlank() && pulse.authorId.isNotBlank()) {
                db.collection("cosmicPosts").document(pulse.id).set(pulse).await()
            }
        }

        // Write seed comments
        SeedData.dummyComments.forEach { (postId, comments) ->
            if (postId.isNotBlank()) {
                comments.forEach { comment ->
                    if (comment.id.isNotBlank()) {
                        db.collection("cosmicPosts").document(postId)
                            .collection("comments").document(comment.id).set(comment).await()
                    }
                }
            }
        }

        // Mark seeded for the user
        db.collection("users").document(currentUserId)
            .collection("meta").document("seeded").set(mapOf("done" to true)).await()
    }
}
