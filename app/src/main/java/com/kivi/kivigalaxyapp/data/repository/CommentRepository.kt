package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kivi.kivigalaxyapp.data.model.PostComment
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommentRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val me get() = auth.currentUser?.uid ?: ""
    private val myName get() = auth.currentUser?.displayName ?: "Explorer"
    private val myAvatar get() = auth.currentUser?.photoUrl?.toString()

    suspend fun postComment(postId: String, text: String, parentCommentId: String? = null) {
        val comment = PostComment(
            postId = postId,
            parentCommentId = parentCommentId,
            authorId = me,
            authorName = myName,
            authorAvatarUrl = myAvatar,
            text = text,
            timestamp = System.currentTimeMillis()
        )

        val batch = firestore.batch()
        val postRef = firestore.collection("cosmicPosts").document(postId)
        val commentRef = postRef.collection("comments").document(comment.id)

        batch.set(commentRef, comment)
        batch.update(postRef, "commentCount", FieldValue.increment(1))

        if (parentCommentId != null) {
            val parentRef = postRef.collection("comments").document(parentCommentId)
            batch.update(parentRef, "replyCount", FieldValue.increment(1))
        }

        batch.commit().await()
    }

    fun observeComments(postId: String): Flow<List<PostComment>> = callbackFlow {
        val subscription = firestore.collection("cosmicPosts").document(postId)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                val comments = snapshot?.toObjects(PostComment::class.java) ?: emptyList()
                trySend(comments)
            }
        awaitClose { subscription.remove() }
    }
}
