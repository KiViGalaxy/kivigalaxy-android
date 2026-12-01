package com.kivi.kivigalaxyapp.data.model

data class PublicGalaxy(
    val userId: String = "",
    val galaxyName: String = "",
    val galaxyNameLower: String = "", // Added for search
    val ownerName: String = "",
    val avatarUrl: String? = null,
    val galaxyImageUrl: String? = null,
    val vibe: String = "Futuristic",
    val energyPoints: Int = 0,
    val elementCount: Int = 0,
    val visitorCount: Int = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val geoHash: String = "",
    val isPublic: Boolean = true,
    val fcmToken: String? = null, // Added for notifications
    val createdAt: Long = 0L,
    val isOnline: Boolean = false // Principal Addition: Real-time presence
)

val PublicGalaxy.visualScale: Float
    get() = when {
        energyPoints > 900 -> 1.4f
        energyPoints > 600 -> 1.2f
        energyPoints > 300 -> 1.0f
        energyPoints > 100 -> 0.85f
        else -> 0.7f
    }
