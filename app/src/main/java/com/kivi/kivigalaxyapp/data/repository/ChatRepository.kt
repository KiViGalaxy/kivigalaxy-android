package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kivi.kivigalaxyapp.data.model.ChatMessage
import com.kivi.kivigalaxyapp.data.model.ChatRoom
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observeMessages(roomId: String): Flow<List<ChatMessage>> = callbackFlow {
        val listener = firestore.collection("chats").document(roomId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val messages = snapshot?.toObjects(ChatMessage::class.java) ?: emptyList()
                trySend(messages)
            }
        awaitClose { listener.remove() }
    }

    suspend fun sendMessage(message: ChatMessage) {
        val roomId = getRoomId(message.senderId, message.receiverId)
        val roomRef = firestore.collection("chats").document(roomId)
        
        firestore.runBatch { batch ->
            // Add message
            val msgRef = roomRef.collection("messages").document(message.id)
            batch.set(msgRef, message)
            
            // Update room metadata
            batch.set(roomRef, mapOf(
                "lastMessage" to message.text,
                "lastTimestamp" to message.timestamp,
                "participantIds" to listOf(message.senderId, message.receiverId)
            ), com.google.firebase.firestore.SetOptions.merge())
        }.await()
    }

    private fun getRoomId(id1: String, id2: String): String {
        return if (id1 < id2) "${id1}_${id2}" else "${id2}_${id1}"
    }

    fun observeRooms(userId: String): Flow<List<ChatRoom>> = callbackFlow {
        val listener = firestore.collection("chats")
            .whereArrayContains("participantIds", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val rooms = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ChatRoom::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(rooms.sortedByDescending { it.lastTimestamp })
            }
        awaitClose { listener.remove() }
    }
}
