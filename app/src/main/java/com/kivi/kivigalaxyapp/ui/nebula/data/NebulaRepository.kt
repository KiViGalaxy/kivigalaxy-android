package com.kivi.kivigalaxyapp.ui.nebula.data

import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.storage.FirebaseStorage
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Conversation
import com.kivi.kivigalaxyapp.ui.nebula.data.model.ConversationType
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageStatus
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NebulaRepository @Inject constructor(
    private val db     : FirebaseFirestore,
    private val auth   : FirebaseAuth,
    private val storage: FirebaseStorage
) {
    private val me get() = auth.currentUser?.uid ?: "demo_me"
    private val TAG = "NebulaRepository"

    // ── CONVERSATIONS ────────────────────────────────────────────────

    fun observeConversations(): Flow<List<Conversation>> = callbackFlow {
        val currentMe = auth.currentUser?.uid
        if (currentMe == null) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val l = db.collection("nebulaConversations")
            .whereArrayContains("memberIds", currentMe)
            .whereEqualTo("isArchived.$currentMe", false)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { s, e ->
                if (e != null) { 
                    Log.e(TAG, "Error observing conversations", e)
                    // If offline, it might still return cached data via s
                    if (e.code != FirebaseFirestoreException.Code.UNAVAILABLE) {
                        trySend(emptyList())
                    }
                    return@addSnapshotListener 
                }
                trySend(s?.toObjects(Conversation::class.java) ?: emptyList())
            }
        awaitClose { l.remove() }
    }

    suspend fun getOrCreateConversation(otherUserId: String): String {
        if (otherUserId.startsWith("demo_")) {
            return when(otherUserId) {
                "demo_nova" -> "demo_conv_1"
                "demo_rex"  -> "demo_conv_2"
                else -> "demo_conv_1"
            }
        }

        val convId = if (me < otherUserId) "${me}_$otherUserId" else "${otherUserId}_$me"
        return try {
            val ref = db.collection("nebulaConversations").document(convId)
            // Use DEFAULT to check server then cache, prevents crash if offline but cache exists
            val snapshot = try { 
                ref.get(Source.DEFAULT).await() 
            } catch (e: Exception) {
                Log.w(TAG, "Fetching from cache only (offline)")
                ref.get(Source.CACHE).await()
            }
            
            if (!snapshot.exists()) {
                // If offline and doesn't exist in cache, we still create a local shell
                val meDoc    = try { db.collection("users").document(me).get().await() } catch(e: Exception) { null }
                val otherDoc = try { db.collection("users").document(otherUserId).get().await() } catch(e: Exception) { null }
                
                val conversation = Conversation(
                    id = convId,
                    memberIds = listOf(me, otherUserId).sorted(),
                    memberNames = listOf(
                        meDoc?.getString("displayName") ?: "You",
                        otherDoc?.getString("displayName") ?: "Explorer"
                    ),
                    memberAvatarUrls = listOf(
                        meDoc?.getString("photoUrl"),
                        otherDoc?.getString("photoUrl")
                    ),
                    memberColors = listOf(0xFF7B2FFF, 0xFF00BCD4),
                    unreadCounts = mapOf(me to 0, otherUserId to 0),
                    isMuted   = mapOf(me to false, otherUserId to false),
                    isPinned  = mapOf(me to false, otherUserId to false),
                    isArchived= mapOf(me to false, otherUserId to false),
                    createdAt = System.currentTimeMillis(),
                    lastMessageTime = System.currentTimeMillis()
                )
                try {
                    ref.set(conversation).await()
                } catch (e: Exception) {
                    Log.w(TAG, "Offline: Conversation creation queued locally")
                }
            }
            convId
        } catch (e: Exception) {
            Log.e(TAG, "Error in getOrCreateConversation (returning deterministic ID)", e)
            convId
        }
    }

    suspend fun createGroupConversation(
        name: String,
        avatarUrl: String?,
        memberIds: List<String>
    ): String? {
        return try {
            val convId = UUID.randomUUID().toString()
            val allMemberIds = (memberIds + me).distinct().sorted()
            
            val memberDocs = try {
                allMemberIds.map { id ->
                    db.collection("users").document(id).get().await()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Offline: Using generic names for group creation", e)
                emptyList()
            }
            
            val conversation = Conversation(
                id = convId,
                type = ConversationType.GROUP,
                memberIds = allMemberIds,
                memberNames = if (memberDocs.isNotEmpty()) memberDocs.map { it.getString("displayName") ?: "Explorer" } else allMemberIds.map { "Explorer" },
                memberAvatarUrls = if (memberDocs.isNotEmpty()) memberDocs.map { it.getString("photoUrl") } else allMemberIds.map { null },
                memberColors = allMemberIds.map { 0xFF7B2FFF },
                groupName = name,
                groupAvatarUrl = avatarUrl,
                groupCreatorId = me,
                unreadCounts = allMemberIds.associateWith { 0 },
                isMuted = allMemberIds.associateWith { false },
                isPinned = allMemberIds.associateWith { false },
                isArchived = allMemberIds.associateWith { false },
                createdAt = System.currentTimeMillis(),
                lastMessage = "Galaxy Cluster Created",
                lastMessageType = MessageType.SYSTEM,
                lastSenderId = me,
                lastMessageTime = System.currentTimeMillis()
            )
            
            try {
                db.collection("nebulaConversations").document(convId).set(conversation).await()
            } catch (e: Exception) {
                Log.w(TAG, "Offline: Group creation queued locally")
            }
            convId
        } catch (e: Exception) {
            Log.e(TAG, "Error creating group conversation", e)
            null
        }
    }

    // ── MESSAGES ─────────────────────────────────────────────────────

    fun observeMessages(conversationId: String): Flow<List<Message>> = callbackFlow {
        if (conversationId.startsWith("demo_")) {
            trySend(emptyList()) 
            awaitClose { }
            return@callbackFlow
        }
        val l = db.collection("nebulaConversations")
            .document(conversationId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .limit(100)
            .addSnapshotListener { s, e ->
                if (e != null) { 
                    Log.e(TAG, "Error observing messages", e)
                    return@addSnapshotListener 
                }
                val msgs = s?.toObjects(Message::class.java)
                    ?.filter { msg ->
                        !msg.isDeleted && me !in msg.deletedFor
                    } ?: emptyList()
                trySend(msgs)
            }
        awaitClose { l.remove() }
    }

    suspend fun sendMessage(conversationId: String, message: Message) {
        if (conversationId.startsWith("demo_")) return
        try {
            val batch = db.batch()
            batch.set(
                db.collection("nebulaConversations")
                    .document(conversationId)
                    .collection("messages")
                    .document(message.id),
                message
            )

            val previewText = when (message.type) {
                MessageType.IMAGE       -> "📸 Photo"
                MessageType.VIDEO       -> "🎬 Video"
                MessageType.VOICE       -> "🎙 Voice note"
                MessageType.POST_SHARE  -> "🪐 Shared a planet"
                else -> message.text
            }

            batch.update(
                db.collection("nebulaConversations").document(conversationId),
                mapOf(
                    "lastMessage"     to previewText,
                    "lastMessageType" to message.type.name,
                    "lastSenderId"    to me,
                    "lastMessageTime" to System.currentTimeMillis()
                )
            )

            try {
                val convSnapshot = db.collection("nebulaConversations")
                    .document(conversationId).get(Source.DEFAULT).await()
                val conv = convSnapshot.toObject(Conversation::class.java)
                
                conv?.memberIds?.filter { it != me }?.forEach { recipientId ->
                    batch.update(
                        db.collection("nebulaConversations").document(conversationId),
                        "unreadCounts.$recipientId", FieldValue.increment(1)
                    )
                }
            } catch (e: Exception) {
                Log.w(TAG, "Offline: Unread count update will sync later")
            }

            batch.commit().await()
        } catch (e: Exception) {
            Log.e(TAG, "Error sending message", e)
        }
    }

    suspend fun markRead(conversationId: String) {
        if (conversationId.startsWith("demo_")) return
        try {
            db.collection("nebulaConversations")
                .document(conversationId)
                .update("unreadCounts.$me", 0).await()

            val unread = try {
                db.collection("nebulaConversations")
                    .document(conversationId)
                    .collection("messages")
                    .whereEqualTo("status", MessageStatus.DELIVERED.name)
                    .whereNotEqualTo("senderId", me)
                    .get(Source.DEFAULT).await()
            } catch (e: Exception) {
                null
            }

            if (unread != null && !unread.isEmpty) {
                val batch = db.batch()
                unread.documents.forEach { doc ->
                    batch.update(doc.reference,
                        mapOf(
                            "status"         to MessageStatus.READ.name,
                            "readBy.$me"     to System.currentTimeMillis()
                        )
                    )
                }
                batch.commit().await()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error marking as read", e)
        }
    }

    suspend fun setTyping(conversationId: String, isTyping: Boolean) {
        if (conversationId.startsWith("demo_")) return
        try {
            val field = if (isTyping) FieldValue.arrayUnion(me)
                else FieldValue.arrayRemove(me)
            db.collection("nebulaConversations")
                .document(conversationId)
                .update("typingMembers", field)
        } catch (e: Exception) {
            Log.e(TAG, "Offline typing status not synced", e)
        }
    }

    suspend fun pinConversation(conversationId: String, pin: Boolean) {
        if (conversationId.startsWith("demo_")) return
        try {
            db.collection("nebulaConversations").document(conversationId)
                .update("isPinned.$me", pin).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error pinning conversation", e)
        }
    }

    suspend fun archiveConversation(conversationId: String) {
        if (conversationId.startsWith("demo_")) return
        try {
            db.collection("nebulaConversations").document(conversationId)
                .update("isArchived.$me", true).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error archiving conversation", e)
        }
    }

    suspend fun toggleNovaBurst(conversationId: String) {
        if (conversationId.startsWith("demo_")) return
        try {
            val ref = db.collection("nebulaConversations").document(conversationId)
            val conv = ref.get(Source.DEFAULT).await().toObject(Conversation::class.java)
            val currentStatus = conv?.novaBurstActive ?: false
            ref.update("novaBurstActive", !currentStatus).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error toggling Nova Burst", e)
        }
    }

    suspend fun sendImages(conversationId: String, uris: List<Uri>): List<String> {
        return try {
            val urls = uris.mapIndexed { i, uri ->
                val path = "nebula_media/$conversationId/${UUID.randomUUID()}_$i"
                val ref  = storage.reference.child(path)
                ref.putFile(uri).await()
                ref.downloadUrl.await().toString()
            }
            val message = Message(
                conversationId = conversationId,
                senderId       = me,
                senderName     = auth.currentUser?.displayName ?: "Explorer",
                type  = if (urls.size == 1) MessageType.IMAGE else MessageType.MULTI_IMAGE,
                mediaUrls = urls,
                mediaUrl  = urls.firstOrNull()
            )
            sendMessage(conversationId, message)
            urls
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading images", e)
            emptyList()
        }
    }

    suspend fun sendVideo(conversationId: String, uri: Uri): String? {
        return try {
            val path = "nebula_media/$conversationId/${UUID.randomUUID()}.mp4"
            val ref  = storage.reference.child(path)
            ref.putFile(uri).await()
            val url  = ref.downloadUrl.await().toString()
            val message = Message(
                conversationId = conversationId,
                senderId = me,
                senderName = auth.currentUser?.displayName ?: "Explorer",
                type = MessageType.VIDEO,
                mediaUrl = url
            )
            sendMessage(conversationId, message)
            url
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading video", e)
            null
        }
    }

    suspend fun sendVoiceNote(
        conversationId: String,
        audioUri: Uri,
        duration: Long,
        waveform: List<Float>
    ): String? {
        return try {
            val path = "nebula_voice/$conversationId/${UUID.randomUUID()}.m4a"
            val ref  = storage.reference.child(path)
            ref.putFile(audioUri).await()
            val url  = ref.downloadUrl.await().toString()
            val message = Message(
                conversationId = conversationId,
                senderId       = me,
                senderName     = auth.currentUser?.displayName ?: "Explorer",
                type           = MessageType.VOICE,
                voiceUrl       = url,
                voiceDuration  = duration,
                voiceWaveform  = waveform.take(30)
            )
            sendMessage(conversationId, message)
            url
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading voice note", e)
            null
        }
    }

    suspend fun toggleReaction(
        conversationId: String,
        messageId: String,
        emoji: String
    ) {
        if (conversationId.startsWith("demo_")) return
        try {
            val msgRef = db.collection("nebulaConversations")
                .document(conversationId)
                .collection("messages")
                .document(messageId)

            val current = msgRef.get(Source.DEFAULT).await()
                .toObject(Message::class.java)
                ?.reactions ?: emptyMap()

            val currentUsers = current[emoji]?.toMutableList() ?: mutableListOf()
            if (me in currentUsers) currentUsers.remove(me) else currentUsers.add(me)

            val updated = current.toMutableMap()
            if (currentUsers.isEmpty()) updated.remove(emoji)
            else updated[emoji] = currentUsers

            msgRef.update("reactions", updated).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error toggling reaction", e)
        }
    }

    suspend fun deleteMessage(conversationId: String, messageId: String) {
        if (conversationId.startsWith("demo_")) return
        try {
            db.collection("nebulaConversations")
                .document(conversationId)
                .collection("messages")
                .document(messageId)
                .update("deletedFor", FieldValue.arrayUnion(me)).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting message", e)
        }
    }

    suspend fun unsendMessage(conversationId: String, messageId: String) {
        if (conversationId.startsWith("demo_")) return
        try {
            db.collection("nebulaConversations")
                .document(conversationId)
                .collection("messages")
                .document(messageId)
                .update("isDeleted", true).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error unsending message", e)
        }
    }

    suspend fun muteConversation(conversationId: String, mute: Boolean) {
        if (conversationId.startsWith("demo_")) return
        try {
            db.collection("nebulaConversations").document(conversationId)
                .update("isMuted.$me", mute).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error muting conversation", e)
        }
    }
}
