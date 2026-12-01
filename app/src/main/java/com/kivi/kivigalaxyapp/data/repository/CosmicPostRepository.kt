package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.PostComment
import com.kivi.kivigalaxyapp.data.model.PostReaction
import com.kivi.kivigalaxyapp.data.model.SeedData
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CosmicPostRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val me get() = auth.currentUser?.uid ?: ""

    suspend fun createPost(post: CosmicPost) {
        val uid = me
        if (uid.isBlank()) return
        
        val postWithAuthor = post.copy(
            authorId = uid,
            authorName = auth.currentUser?.displayName ?: "Explorer_${uid.take(4)}",
            authorAvatarUrl = auth.currentUser?.photoUrl?.toString(),
            timestamp = System.currentTimeMillis()
        )
        
        try {
            val batch = firestore.batch()
            val globalPostRef = firestore.collection("cosmicPosts").document(postWithAuthor.id)
            val userPostRef = firestore.collection("galaxies").document(uid)
                .collection("posts").document(postWithAuthor.id)
                
            batch.set(globalPostRef, postWithAuthor)
            batch.set(userPostRef, postWithAuthor)
            
            batch.commit().await()
        } catch (e: Exception) {
            // Handle offline or Firebase not setup
        }
    }

    suspend fun repost(originalPost: CosmicPost, quoteText: String? = null) {
        val uid = me
        if (uid.isBlank()) return

        val repostId = UUID.randomUUID().toString()
        val repost = CosmicPost(
            id = repostId,
            authorId = uid,
            authorName = auth.currentUser?.displayName ?: "Explorer_${uid.take(4)}",
            authorAvatarUrl = auth.currentUser?.photoUrl?.toString(),
            text = originalPost.text,
            mediaUrls = originalPost.mediaUrls,
            mediaType = originalPost.mediaType,
            planetStyle = originalPost.planetStyle,
            planetColor = originalPost.planetColor,
            isRepost = true,
            originalPostId = originalPost.id,
            originalAuthorId = originalPost.authorId,
            quoteText = quoteText,
            timestamp = System.currentTimeMillis()
        )

        try {
            val batch = firestore.batch()
            
            // 1. Save the new repost
            val globalPostRef = firestore.collection("cosmicPosts").document(repostId)
            val userPostRef = firestore.collection("galaxies").document(uid)
                .collection("posts").document(repostId)
            batch.set(globalPostRef, repost)
            batch.set(userPostRef, repost)

            // 2. Increment repost count on original post
            val originalRef = firestore.collection("cosmicPosts").document(originalPost.id)
            batch.update(originalRef, "repostCount", FieldValue.increment(1))
            
            // Also update in author's personal galaxy collection
            val originalUserPostRef = firestore.collection("galaxies").document(originalPost.authorId)
                .collection("posts").document(originalPost.id)
            batch.update(originalUserPostRef, "repostCount", FieldValue.increment(1))

            batch.commit().await()
        } catch (e: Exception) { }
    }

    suspend fun toggleReaction(postId: String, userId: String, emoji: String) {
        if (postId.isBlank() || userId.isBlank()) return
        
        try {
            val reactionRef = firestore.collection("users").document(userId)
                .collection("reactions").document(postId)
            val postRef = firestore.collection("cosmicPosts").document(postId)

            firestore.runTransaction { transaction ->
                val currentReaction = transaction.get(reactionRef)
                
                if (currentReaction.exists() && currentReaction.getString("emoji") == emoji) {
                    // Remove reaction
                    transaction.delete(reactionRef)
                    transaction.update(postRef, "reactionCount", FieldValue.increment(-1))
                } else {
                    // Add or change reaction
                    if (!currentReaction.exists()) {
                        transaction.update(postRef, "reactionCount", FieldValue.increment(1))
                    }
                    transaction.set(reactionRef, mapOf(
                        "emoji" to emoji,
                        "timestamp" to System.currentTimeMillis(),
                        "postId" to postId
                    ))
                }
            }.await()
        } catch (e: Exception) { }
    }

    fun observeUserReactions(userId: String): Flow<Map<String, PostReaction>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptyMap())
            return@callbackFlow
        }
        val subscription = firestore.collection("users").document(userId)
            .collection("reactions")
            .addSnapshotListener { snapshot, _ ->
                val reactions = snapshot?.documents?.associate { doc ->
                    doc.id to PostReaction(
                        emoji = doc.getString("emoji") ?: "❤",
                        postId = doc.getString("postId") ?: doc.id,
                        userId = userId
                    )
                } ?: emptyMap()
                trySend(reactions)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addComment(postId: String, text: String, parentId: String? = null) {
        val uid = me
        if (uid.isBlank() || postId.isBlank()) return

        val comment = PostComment(
            id = UUID.randomUUID().toString(),
            authorId = uid,
            authorName = auth.currentUser?.displayName ?: "Explorer",
            authorAvatarUrl = auth.currentUser?.photoUrl?.toString(),
            text = text,
            parentCommentId = parentId,
            timestamp = System.currentTimeMillis()
        )

        try {
            val batch = firestore.batch()
            val commentRef = firestore.collection("cosmicPosts").document(postId)
                .collection("comments").document(comment.id)
            
            batch.set(commentRef, comment)
            
            // Increment comment count on post
            val postRef = firestore.collection("cosmicPosts").document(postId)
            batch.update(postRef, "commentCount", FieldValue.increment(1))
            
            batch.commit().await()
        } catch (e: Exception) { }
    }

    fun observeComments(postId: String): Flow<List<PostComment>> = callbackFlow {
        if (postId.isBlank()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val subscription = firestore.collection("cosmicPosts").document(postId)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val comments = snapshot?.toObjects(PostComment::class.java) ?: emptyList()
                trySend(comments)
            }
        awaitClose { subscription.remove() }
    }

    fun observeGlobalFeed(): Flow<List<CosmicPost>> = callbackFlow {
        val subscription = firestore.collection("cosmicPosts")
            .whereEqualTo("isPulseSignal", false)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(SeedData.dummyPosts)
                    return@addSnapshotListener
                }
                val posts = snapshot?.toObjects(CosmicPost::class.java) ?: emptyList()
                trySend(if (posts.isEmpty()) SeedData.dummyPosts else posts)
            }
        awaitClose { subscription.remove() }
    }.onStart { emit(SeedData.dummyPosts) }

    fun observePulses(): Flow<List<CosmicPost>> = callbackFlow {
        val subscription = firestore.collection("cosmicPosts")
            .whereEqualTo("isPulseSignal", true)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(SeedData.dummyPulseSignals)
                    return@addSnapshotListener
                }
                val posts = snapshot?.toObjects(CosmicPost::class.java) ?: emptyList()
                trySend(if (posts.isEmpty()) SeedData.dummyPulseSignals else posts)
            }
        awaitClose { subscription.remove() }
    }.onStart { emit(SeedData.dummyPulseSignals) }

    fun observeUserPosts(userId: String): Flow<List<CosmicPost>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val subscription = firestore.collection("galaxies").document(userId)
            .collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val posts = snapshot?.toObjects(CosmicPost::class.java) ?: emptyList()
                trySend(posts)
            }
        awaitClose { subscription.remove() }
    }
}
