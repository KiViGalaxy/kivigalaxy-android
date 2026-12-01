package com.kivi.kivigalaxyapp.data.model

data class NebulaChatRoom(
    val id              : String       = "",
    val memberIds       : List<String> = emptyList(),
    val memberNames     : List<String> = emptyList(),
    val memberAvatarUrls: List<String?> = emptyList(),
    val lastMessage     : String       = "",
    val lastMessageTime : Long         = 0L,
    val lastSenderId    : String       = "",
    val unreadCounts    : Map<String, Int> = emptyMap(), // userId → unread count
    val isActive        : Boolean      = true,
    val hasPulse        : Boolean      = false,
    val isPulseSeen     : Boolean      = false
)
