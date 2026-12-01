package com.kivi.kivigalaxyapp.data.model

import java.util.UUID

data class NebulaMessage(
    val id          : String      = UUID.randomUUID().toString(),
    val roomId      : String      = "",
    val senderId    : String      = "",
    val senderName  : String      = "",
    val text        : String      = "",
    val mediaUrl    : String?     = null,
    val mediaType   : MediaType   = MediaType.NONE,
    val replyToId   : String?     = null,
    val replyPreview: String?     = null,
    val isRead      : Boolean     = false,
    val reactions   : Map<String,String> = emptyMap(), // userId → emoji
    val timestamp   : Long        = System.currentTimeMillis()
)
