package com.kivi.kivigalaxyapp.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.kivi.kivigalaxyapp.data.model.MediaType
import com.kivi.kivigalaxyapp.data.model.NebulaChatRoom
import com.kivi.kivigalaxyapp.data.model.NebulaMessage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NebulaChatRepository @Inject constructor(
    private val db  : FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val storage: FirebaseStorage
) {
    private val me get() = auth.currentUser?.uid ?: ""

    // Get or create chat room between two mutual followers
    suspend fun getOrCreateRoom(otherUserId: String): String {
        val roomId = listOf(me, otherUserId).sorted().joinToString("_")
        val roomRef = db.collection("nebulaChatRooms").document(roomId)

        if (!roomRef.get().await().exists()) {
            val meDoc    = db.collection("users").document(me).get().await()
            val otherDoc = db.collection("users").document(otherUserId).get().await()

            roomRef.set(NebulaChatRoom(
                id          = roomId,
                memberIds   = listOf(me, otherUserId).sorted(),
                memberNames = listOf(
                    meDoc.getString("displayName") ?: "",
                    otherDoc.getString("displayName") ?: ""
                ),
                memberAvatarUrls = listOf(
                    meDoc.getString("photoUrl"),
                    otherDoc.getString("photoUrl")
                ),
                unreadCounts = mapOf(me to 0, otherUserId to 0),
                isActive     = true
            )).await()
        }
        return roomId
    }

    // Observe all chat rooms for current user
    fun observeInbox(): Flow<List<NebulaChatRoom>> = callbackFlow {
        val l = db.collection("nebulaChatRooms")
            .whereArrayContains("memberIds", me)
            .whereEqualTo("isActive", true)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { s, _ ->
                trySend(s?.toObjects(NebulaChatRoom::class.java) ?: emptyList())
            }
        awaitClose { l.remove() }
    }

    // Observe messages in a room (real-time)
    fun observeMessages(roomId: String): Flow<List<NebulaMessage>> = callbackFlow {
        val l = db.collection("nebulaChatRooms")
            .document(roomId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .limit(100)
            .addSnapshotListener { s, e ->
                if (e != null) { close(e); return@addSnapshotListener }
                trySend(s?.toObjects(NebulaMessage::class.java) ?: emptyList())
            }
        awaitClose { l.remove() }
    }

    // Send a text message
    suspend fun sendMessage(roomId: String, message: NebulaMessage) {
        val batch = db.batch()

        // Add message
        batch.set(
            db.collection("nebulaChatRooms")
                .document(roomId).collection("messages")
                .document(message.id),
            message
        )

        // Update room last message
        batch.update(db.collection("nebulaChatRooms").document(roomId),
            mapOf(
                "lastMessage"     to message.text.ifEmpty { "📎 Media" },
                "lastMessageTime" to FieldValue.serverTimestamp(),
                "lastSenderId"    to me
            )
        )

        // Increment unread for recipient
        val recipientId = getRecipientId(roomId)
        batch.update(db.collection("nebulaChatRooms").document(roomId),
            "unreadCounts.$recipientId", FieldValue.increment(1))

        batch.commit().await()
    }

    // Send media — upload to Storage then send message
    suspend fun sendMedia(roomId: String, uri: Uri, type: MediaType): String {
        val path = "nebula_media/$roomId/${UUID.randomUUID()}"
        val ref  = storage.reference.child(path)
        ref.putFile(uri).await()
        val url = ref.downloadUrl.await().toString()

        val message = NebulaMessage(
            roomId    = roomId,
            senderId  = me,
            senderName= auth.currentUser?.displayName ?: "",
            mediaUrl  = url,
            mediaType = type,
            text      = ""
        )
        sendMessage(roomId, message)
        return url
    }

    // Mark messages as read
    suspend fun markRead(roomId: String) {
        db.collection("nebulaChatRooms").document(roomId)
            .update("unreadCounts.$me", 0).await()
    }

    // Typing indicator — write to room doc, auto-expire
    suspend fun setTyping(roomId: String, isTyping: Boolean) {
        db.collection("nebulaChatRooms").document(roomId)
            .update("typing.$me", if (isTyping) FieldValue.serverTimestamp() else null)
    }

    // Observe typing status of the other user
    fun observeOtherTyping(roomId: String, otherUserId: String): Flow<Boolean> =
        callbackFlow {
            val l = db.collection("nebulaChatRooms").document(roomId)
                .addSnapshotListener { s, _ ->
                    val typingTs = s?.getTimestamp("typing.$otherUserId")
                    val isTyping = typingTs != null &&
                        (System.currentTimeMillis() - typingTs.toDate().time) < 5000
                    trySend(isTyping)
                }
            awaitClose { l.remove() }
        }

    // React to a message
    suspend fun reactToMessage(roomId: String, messageId: String, emoji: String) {
        db.collection("nebulaChatRooms")
            .document(roomId).collection("messages").document(messageId)
            .update("reactions.$me", emoji).await()
    }

    private fun getRecipientId(roomId: String): String {
        return roomId.split("_").first { it != me }
    }
}
