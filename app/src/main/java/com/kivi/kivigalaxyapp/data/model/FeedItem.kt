package com.kivi.kivigalaxyapp.data.model

data class FeedItem(
    val id                : String       = "",
    val authorId          : String       = "",
    val authorName        : String       = "",
    val authorAvatarUrl   : String?      = null,
    val authorGalaxyName  : String       = "",
    val contentType       : FeedItemType = FeedItemType.POST,
    val postId            : String?      = null,    // links to GalaxyPost
    val elementId         : String?      = null,    // links to GalaxyElement
    val previewText       : String       = "",
    val previewImageUrl   : String?      = null,
    val planetColorHex    : Long         = 0xFF7B2FFF,
    val positionX         : Float        = 0f,      // normalised canvas position
    val positionY         : Float        = 0f,
    val reactionCount     : Int          = 0,
    val commentCount      : Int          = 0,
    val isFromMutual      : Boolean      = false,   // from mutual follow?
    val timestamp         : Long         = 0L
)

enum class FeedItemType { POST, ELEMENT, PULSE_SIGNAL }
