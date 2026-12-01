package com.kivi.kivigalaxyapp.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Premium User Profile model for KiviGalaxy.
 * Optimized for Instagram-quality experience and Firestore performance.
 */
@IgnoreExtraProperties
data class UserProfile(
    val userId           : String            = "",
    val displayName      : String            = "",
    val username         : String            = "",
    val handle           : String            = "", // Primary handle for @mentions and ProfileHeader
    val galaxyName       : String            = "",
    val bio              : String            = "",
    val website          : String            = "",
    val photoUrl         : String?           = null,
    val bannerUrl        : String?           = null, 
    val location         : String            = "", 
    val avatarConfigId   : String?           = null,
    val useAvatar        : Boolean           = false,
    val vibe             : String            = "Futuristic",
    val moodEmoji        : String            = "🌌",
    val moodColor        : Long              = 0xFF00E5FF,
    val interests        : List<String>      = emptyList(),
    val socialLinks      : Map<String, String> = emptyMap(),
    val energyPoints     : Int               = 0,
    val galaxyTier       : String            = "Nebula",
    val followerCount    : Int               = 0,
    val followingCount   : Int               = 0,
    val postCount        : Int               = 0,
    val isPublic         : Boolean           = true,
    val isVerified       : Boolean           = false,
    val profileComplete  : Boolean           = false,
    val joinedAt         : Long              = 0L,
    
    // Privacy settings
    val whoCanMessage    : WhoCanMessage     = WhoCanMessage.MUTUAL,
    val whoCanSeeGalaxy  : WhoCanSee         = WhoCanSee.EVERYONE,
    val showOnlineStatus : Boolean           = true,
    val showReadReceipts : Boolean           = true,

    // Notification settings
    val notifyReactions  : Boolean           = true,
    val notifyFollows    : Boolean           = true,
    val notifyMessages   : Boolean           = true,
    val notifyComments   : Boolean           = true,
    val notifyReposts    : Boolean           = true,

    // Theme settings
    val animationIntensity: Float            = 1.0f,
    val themeId          : String            = "classic_space"
)

enum class WhoCanMessage {
    EVERYONE, MUTUAL, NOBODY;
    
    val displayName: String
        get() = when (this) {
            EVERYONE -> "Everyone"
            MUTUAL   -> "Mutual Galaxies"
            NOBODY   -> "Nobody"
        }
}

enum class WhoCanSee {
    EVERYONE, FOLLOWERS, NOBODY;
    
    val displayName: String
        get() = when (this) {
            EVERYONE  -> "Everyone"
            FOLLOWERS -> "Galaxies I Orbit"
            NOBODY    -> "Nobody"
        }
}
