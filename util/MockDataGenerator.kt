package com.kivi.kivigalaxy.util

import com.kivi.kivigalaxy.data.model.*
import java.util.UUID

object MockDataGenerator {
    fun getMockFeedItems(): List<FeedItem> {
        val now = System.currentTimeMillis()
        return listOf(
            FeedItem(
                id = "m1",
                authorId = "user1",
                authorName = "Arjun",
                authorAvatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Arjun",
                authorGalaxyName = "Nebula Nexus",
                contentType = FeedItemType.POST,
                previewText = "Just discovered a new binary star system in the Orion sector! The light signature is unlike anything I've seen.",
                planetColorHex = 0xFF7B2FFF, // Deep Purple
                positionX = 0.15f,
                positionY = 0.25f,
                timestamp = now - 300000
            ),
            FeedItem(
                id = "m2",
                authorId = "user2",
                authorName = "Zara",
                authorAvatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Zara",
                authorGalaxyName = "Starlight Sanctuary",
                contentType = FeedItemType.ELEMENT,
                previewText = "Successfully stabilized the Core Essence. My galaxy feels more alive than ever today.",
                planetColorHex = 0xFF00E5FF, // Cyan
                positionX = 0.85f,
                positionY = 0.35f,
                timestamp = now - 3600000
            ),
            FeedItem(
                id = "m3",
                authorId = "user3",
                authorName = "Kael",
                authorAvatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Kael",
                authorGalaxyName = "Void Voyager",
                contentType = FeedItemType.PULSE_SIGNAL,
                previewText = "Broadcast: Seeking fellow explorers for the upcoming cosmic event. Join my orbit if you can hear this.",
                planetColorHex = 0xFFE040FB, // Magenta
                positionX = 0.25f,
                positionY = 0.75f,
                timestamp = now - 7200000
            ),
            FeedItem(
                id = "m4",
                authorId = "user4",
                authorName = "Luna",
                authorAvatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Luna",
                authorGalaxyName = "Lunar Labyrinth",
                contentType = FeedItemType.POST,
                previewText = "The shadows on the dark side of the moon are shifting. Something is waking up.",
                planetColorHex = 0xFF4FC3F7, // Light Blue
                positionX = 0.75f,
                positionY = 0.85f,
                timestamp = now - 1800000
            )
        )
    }

    fun getMockMutualMembers(): List<PublicGalaxy> {
        return listOf(
            PublicGalaxy(
                userId = "user1",
                ownerName = "Arjun",
                avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Arjun",
                galaxyName = "Nebula Nexus"
            ),
            PublicGalaxy(
                userId = "user2",
                ownerName = "Zara",
                avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Zara",
                galaxyName = "Starlight Sanctuary"
            )
        )
    }

    fun getMockSignals(): List<Signal> {
        val now = System.currentTimeMillis()
        return listOf(
            Signal(
                id = "s1",
                type = SignalType.VISIT,
                fromUserId = "user1",
                fromUserName = "Arjun",
                fromAvatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Arjun",
                timestamp = now - 300000,
                isRead = false
            ),
            Signal(
                id = "s2",
                type = SignalType.REACTION,
                fromUserId = "user2",
                fromUserName = "Zara",
                fromAvatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Zara",
                timestamp = now - 3600000,
                isRead = true
            ),
            Signal(
                id = "s3",
                type = SignalType.MENTION,
                fromUserId = "user3",
                fromUserName = "Kael",
                fromAvatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Kael",
                timestamp = now - 86400000,
                isRead = false
            )
        )
    }
}
