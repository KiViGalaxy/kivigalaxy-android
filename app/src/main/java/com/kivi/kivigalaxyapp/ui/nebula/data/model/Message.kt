package com.kivi.kivigalaxyapp.ui.nebula.data.model

import java.util.UUID

data class Message(
    val id              : String         = UUID.randomUUID().toString(),
    val conversationId  : String         = "",
    val senderId        : String         = "",
    val senderName      : String         = "",
    val senderAvatarUrl : String?        = null,
    val senderColor     : Long           = 0xFF7B2FFF,

    // Content
    val type            : MessageType    = MessageType.TEXT,
    val text            : String         = "",
    val mediaUrl        : String?        = null,
    val mediaUrls       : List<String>   = emptyList(),  // Multi-image
    val mediaThumbnail  : String?        = null,
    val mediaWidth      : Int            = 0,
    val mediaHeight     : Int            = 0,
    val mediaDuration   : Long?          = null,   // Video/voice duration ms
    val mediaSize       : Long?          = null,

    // Shared post
    val sharedPostId    : String?        = null,
    val sharedPostPreview: SharedPostPreview? = null,

    // Link preview
    val linkUrl         : String?        = null,
    val linkPreview     : LinkPreview?   = null,

    // Voice note
    val voiceUrl        : String?        = null,
    val voiceDuration   : Long?          = null,
    val voiceWaveform   : List<Float>    = emptyList(),  // 30 amplitude values

    // Reply chain
    val replyToId       : String?        = null,
    val replyToPreview  : ReplyPreview?  = null,

    // Reactions Map<emoji, List<userId>>
    val reactions       : Map<String, List<String>> = emptyMap(),

    // Status
    val status          : MessageStatus  = MessageStatus.SENT,
    val readBy          : Map<String, Long> = emptyMap(),  // userId → timestamp
    val isNovaBurst     : Boolean        = false,          // Disappearing
    val novaBurstExpiry : Long?          = null,
    val isDeleted       : Boolean        = false,
    val deletedFor      : List<String>   = emptyList(),    // userId list

    val timestamp       : Long           = System.currentTimeMillis()
)

data class SharedPostPreview(
    val postId      : String = "",
    val authorName  : String = "",
    val text        : String = "",
    val thumbnailUrl: String? = null,
    val planetColor : Long   = 0xFF7B2FFF
)

data class LinkPreview(
    val url         : String = "",
    val title       : String = "",
    val description : String = "",
    val imageUrl    : String? = null,
    val siteName    : String = ""
)

data class ReplyPreview(
    val messageId  : String = "",
    val senderName : String = "",
    val text       : String = "",
    val mediaUrl   : String? = null,
    val type       : MessageType = MessageType.TEXT
)

enum class MessageType {
    TEXT, IMAGE, VIDEO, MULTI_IMAGE, VOICE,
    POST_SHARE, LINK, STICKER, GIF,
    NOVA_BURST_START, NOVA_BURST_END,
    SYSTEM      // "You are now in the same galaxy" etc
}

enum class MessageStatus { SENDING, SENT, DELIVERED, READ, FAILED }
