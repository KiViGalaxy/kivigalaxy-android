package com.kivi.kivigalaxyapp.util

import com.kivi.kivigalaxyapp.data.model.*
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object MockDataGenerator {
    private val names = listOf(
        "Arjun", "Zara", "Kael", "Luna", "Nova", "Zenon", "Orion", "Lyra", "Cassian", "Vega",
        "Solis", "Astra", "Draco", "Maia", "Rigel", "Altair", "Sirius", "Castor", "Pollux", "Deneb",
        "Antares", "Spica", "Regulus", "Fomalhaut", "Eridani", "Polaris", "Mera", "Koda", "Atlas", "Lyra",
        "Phoenix", "Cygnus", "Kepler", "Draco", "Andromeda", "Perseus", "Leo", "Aries", "Taurus", "Gemini",
        "Aquila", "Canis", "Auriga", "Bootes", "Cetus", "Corvus", "Hydra", "Lupus", "Musca", "Pavo"
    )

    private val galaxyNames = listOf(
        "Nebula Nexus", "Starlight Sanctuary", "Void Voyager", "Lunar Labyrinth", "Supernova Suite",
        "Zenith Zone", "Orion Outpost", "Lyra Lattice", "Cassian Core", "Vega Valley",
        "Solaris Station", "Astral Abyss", "Draco Dome", "Maia Matrix", "Rigel Ridge",
        "Altair Apex", "Sirius Sphere", "Castor Cluster", "Pollux Pillar", "Deneb Delta",
        "Antares Anchor", "Spica Spire", "Regulus Realm", "Fomalhaut Fort", "Eridani Edge",
        "Polaris Port", "Mera Moon", "Koda Kingdom", "Atlas Ark", "Lyra Loop",
        "Phoenix Point", "Cygnus City", "Kepler Knot", "Draco Drift", "Andromeda Area", "Perseus Path",
        "Aquila Air", "Canis Camp", "Auriga Arch", "Bootes Base", "Cetus Coast", "Corvus Cliff"
    )

    private val planetColors = listOf(
        0xFF7B2FFF, // Deep Purple
        0xFF00E5FF, // Cyan
        0xFFE040FB, // Magenta
        0xFF4FC3F7, // Light Blue
        0xFFFFD700, // Gold
        0xFFA5D6A7, // Pale Green
        0xFFFFAB91, // Coral
        0xFFCE93D8, // Light Purple
        0xFF80CBC4, // Teal
        0xFFFFF59D, // Soft Yellow
        0xFFBCAAA4, // Warm Brown
        0xFFB0BEC5  // Blue Gray
    )

    private val vibes = listOf("Futuristic", "Minimalist", "Cosmic", "Cyberpunk", "Zen", "Ethereal", "Void", "Solar")

    fun getMockUserProfile(): UserProfile {
        return UserProfile(
            userId = "current_user_123",
            displayName = "Kishan Kivi",
            username = "kishankivi",
            handle = "kishankivi",
            galaxyName = "Andromeda Prime",
            bio = "Exploring the cosmic boundaries of mobile development. Living in the nexus of code and creativity. 🚀✨",
            website = "https://kivigalaxy.com",
            photoUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Kishan",
            bannerUrl = "https://images.unsplash.com/photo-1464802686167-b939a6910659?q=80&w=1000",
            location = "Neo Tokyo, Sector 7",
            vibe = "Futuristic",
            moodEmoji = "🚀",
            interests = listOf("Space Exploration", "AI & Tech", "Gaming", "Photography", "Coding"),
            followerCount = 12500,
            followingCount = 420,
            postCount = 85,
            energyPoints = 2500,
            galaxyTier = "Nebula",
            isVerified = true,
            joinedAt = System.currentTimeMillis() - 15552000000L // ~6 months ago
        )
    }

    fun getMockFeedItems(): List<FeedItem> {
        val now = System.currentTimeMillis()
        val items = mutableListOf<FeedItem>()
        for (i in 0 until 80) {
            val nameIndex = i % names.size
            val name = names[nameIndex]
            val galaxy = galaxyNames[nameIndex % galaxyNames.size]
            val color = planetColors[Random.nextInt(planetColors.size)]
            val quadrant = i % 8
            val baseAngle = (quadrant * PI / 4.0)
            val distance = if (i < 8) 0.22f + Random.nextFloat() * 0.20f else 3.8f + Random.nextFloat() * 15.0f
            val angleSpread = (Random.nextFloat() - 0.5f) * (PI / 4.0)
            val finalAngle = baseAngle + angleSpread
            val px = 0.5f + (distance * cos(finalAngle)).toFloat()
            val py = 0.5f + (distance * sin(finalAngle)).toFloat()
            items.add(FeedItem(
                id = UUID.randomUUID().toString(),
                authorId = "user_$i",
                authorName = name,
                authorAvatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=$name",
                authorGalaxyName = galaxy,
                contentType = if (i % 5 == 0) FeedItemType.ELEMENT else FeedItemType.POST,
                previewText = getCosmicText(i),
                planetColorHex = color,
                positionX = px,
                positionY = py,
                timestamp = now - (i * 3600000L)
            ))
        }
        return items
    }

    private fun getCosmicText(index: Int): String {
        val quotes = listOf(
            "Just discovered a new binary star system in the Orion sector!",
            "Successfully stabilized the Core Essence. My galaxy feels more alive than ever.",
            "Seeking fellow explorers for the upcoming cosmic event. 📡",
            "The shadows on the dark side of the moon are shifting. 🌑",
            "Reached Level 10! The cosmic energy is surging. 🚀",
            "New Element: 'Aether Crystal' placed. It adds a beautiful resonance. 💎",
            "Observed a nebula collapse today. Beauty in destruction. 🌌",
            "Signal received from an unknown quadrant. Decrypting... 🔐",
            "My central orb is vibrating with pure starlight. ✨",
            "Transmitting data packets to the edge of the void. 🛰️"
        )
        return quotes[index % quotes.size]
    }

    fun getMockMutualMembers(): List<PublicGalaxy> {
        val members = mutableListOf<PublicGalaxy>()
        for (i in 0 until 40) { 
            val nameIndex = (i + 5) % names.size
            val name = names[nameIndex]
            members.add(PublicGalaxy(
                userId = "user_m_$i",
                ownerName = name,
                avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=$name",
                galaxyName = galaxyNames[nameIndex % galaxyNames.size],
                energyPoints = Random.nextInt(100, 5000),
                vibe = vibes[Random.nextInt(vibes.size)],
                isOnline = i < 5 // First few are online for testing
            ))
        }
        return members
    }

    fun getMockSignals(): List<Signal> {
        val now = System.currentTimeMillis()
        val signals = mutableListOf<Signal>()
        val types = SignalType.values()
        for (i in 0 until 30) { // Increased to 30 for better testing
            val nameIndex = Random.nextInt(names.size)
            val name = names[nameIndex]
            val type = types[i % types.size]
            signals.add(Signal(
                id = UUID.randomUUID().toString(), // FIXED: Using UUID to prevent collision crashes
                type = type,
                fromUserId = "user_s_$i",
                fromUserName = name,
                fromAvatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=$name",
                galaxyName = galaxyNames[nameIndex % galaxyNames.size],
                emoji = if (type == SignalType.REACTION) listOf("🚀", "✨", "🔥", "💎", "👾").random() else null,
                thoughtContent = if (type == SignalType.THOUGHT_DROP) "This space is incredible! Love the vibe." else null,
                timestamp = now - (i * 1200000L),
                isRead = i > 10
            ))
        }
        return signals
    }
}
