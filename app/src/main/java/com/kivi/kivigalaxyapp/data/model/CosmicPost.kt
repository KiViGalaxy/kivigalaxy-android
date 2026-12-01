package com.kivi.kivigalaxyapp.data.model

import java.util.UUID

data class CosmicPost(
    val id              : String         = UUID.randomUUID().toString(),
    val authorId        : String         = "",
    val authorName      : String         = "",
    val authorAvatarUrl : String?        = null,
    val authorGalaxyName: String         = "",

    // Content
    val text            : String         = "",
    val mediaUrls       : List<String>   = emptyList(),
    val mediaType       : MediaType      = MediaType.NONE,

    // Post appearance in galaxy
    val planetStyle     : PlanetStyle    = PlanetStyle.ROCKY,
    val planetColor     : Long           = 0xFF7B2FFF,
    val positionX       : Float          = 0.5f,
    val positionY       : Float          = 0.5f,
    val orbitalDistance : Float          = 0.5f, // Added for orbital view compatibility
    val orbitalAngle    : Float          = 0f,   // Added for orbital view compatibility

    // Social metrics
    val reactionCount   : Int            = 0,
    val commentCount    : Int            = 0,
    val repostCount     : Int            = 0,
    val viewCount       : Int            = 0,
    val reactionSummary : Map<String, Int> = emptyMap(), // emoji → count

    // Repost chain
    val isRepost        : Boolean        = false,
    val originalPostId  : String?        = null,
    val originalAuthorId: String?        = null,
    val quoteText       : String?        = null,   // for quote-repost

    // Pulse signal (like Instagram Story — 24h)
    val isPulseSignal   : Boolean        = false,
    val expiresAt       : Long?          = null,

    val isPublic        : Boolean        = true,
    val timestamp       : Long           = System.currentTimeMillis()
)

enum class MediaType { NONE, TEXT, IMAGE, VIDEO, AUDIO, MULTI }
