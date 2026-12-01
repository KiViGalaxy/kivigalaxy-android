package com.kivi.kivigalaxyapp.ui.nebula.data.model

data class Conversation(
    val id              : String           = "",
    val type            : ConversationType = ConversationType.DIRECT,

    // Members
    val memberIds       : List<String>     = emptyList(),
    val memberNames     : List<String>     = emptyList(),
    val memberAvatarUrls: List<String?>    = emptyList(),
    val memberColors    : List<Long>       = emptyList(),  // Planet colour per user

    // Group-only
    val groupName       : String?          = null,
    val groupAvatarUrl  : String?          = null,
    val groupCreatorId  : String           = "",

    // Last message
    val lastMessage     : String           = "",
    val lastMessageType : MessageType      = MessageType.TEXT,
    val lastSenderId    : String           = "",
    val lastMessageTime : Long             = 0L,

    // State per user — Map<userId, value>
    val unreadCounts    : Map<String, Int>      = emptyMap(),
    val isMuted         : Map<String, Boolean>  = emptyMap(),
    val isPinned        : Map<String, Boolean>  = emptyMap(),
    val isArchived      : Map<String, Boolean>  = emptyMap(),

    // Nova burst (disappearing) mode
    val novaBurstActive : Boolean          = false,
    val novaBurstTimer  : Int              = 30,   // seconds

    // Online presence (updated by client heartbeat)
    val onlineMembers   : List<String>     = emptyList(),
    val typingMembers   : List<String>     = emptyList(),

    val isMessageRequest: Boolean          = false,
    val createdAt       : Long             = 0L,
    
    // Story/Pulse integration
    val hasPulse        : Boolean          = false,
    val isPulseSeen     : Boolean          = false
)

enum class ConversationType { DIRECT, GROUP }
