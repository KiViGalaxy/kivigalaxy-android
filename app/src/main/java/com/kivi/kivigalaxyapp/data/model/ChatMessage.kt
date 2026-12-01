package com.kivi.kivigalaxyapp.data.model

import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.UUID

@IgnoreExtraProperties
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val senderId: String = "",
    val receiverId: String = "",
    val text: String = "",
    val mediaUrl: String? = null,
    val mediaType: String? = null, // "image", "video", "audio"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

data class ChatRoom(
    val id: String = "",
    val participantIds: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Map<String, Int> = emptyMap()
)
