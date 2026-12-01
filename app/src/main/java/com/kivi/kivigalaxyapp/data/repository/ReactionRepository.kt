package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.kivi.kivigalaxyapp.data.model.PostReaction
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReactionRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val me get() = auth.currentUser?.uid ?: ""
    private val myName get() = auth.currentUser?.displayName ?: "Explorer"

    suspend fun reactToPost(postId: String, emoji: String) {
        val reaction = PostReaction(
            postId = postId,
            userId = me,
            userName = myName,
            emoji = emoji
        )

        val batch = firestore.batch()
        val postRef = firestore.collection("cosmicPosts").document(postId)
        val reactionRef = postRef.collection("reactions").document(me)

        batch.set(reactionRef, reaction)
        batch.update(postRef, "reactionCount", FieldValue.increment(1))
        batch.update(postRef, "reactionSummary.$emoji", FieldValue.increment(1))

        batch.commit().await()
    }

    suspend fun removeReaction(postId: String, emoji: String) {
        val batch = firestore.batch()
        val postRef = firestore.collection("cosmicPosts").document(postId)
        val reactionRef = postRef.collection("reactions").document(me)

        batch.delete(reactionRef)
        batch.update(postRef, "reactionCount", FieldValue.increment(-1))
        batch.update(postRef, "reactionSummary.$emoji", FieldValue.increment(-1))

        batch.commit().await()
    }
}
