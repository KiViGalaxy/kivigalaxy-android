package com.kivi.kivigalaxyapp.data.model

object SeedData {

    private val names = listOf(
        "Arjun", "Zara", "Kael", "Luna", "Nova", "Zenon", "Orion", "Lyra", "Cassian", "Vega",
        "Solis", "Astra", "Draco", "Maia", "Rigel", "Altair", "Sirius", "Castor", "Pollux", "Deneb",
        "Antares", "Spica", "Regulus", "Fomalhaut", "Eridani", "Polaris", "Mera", "Koda", "Atlas", "Selene"
    )

    private val bioTemplates = listOf(
        "Exploring the cosmic boundaries of mobile development. Living in the nexus of code and creativity. 🚀✨",
        "Astrophotographer & Space Enthusiast. Searching for the light in the deepest corners of the cosmos. 🌌",
        "Nocturnal thinker. Designing the future of lunar habitats. 🌙💻",
        "Silence is the loudest sound in the universe. Exploring the empty spaces. 🛸🖤",
        "Merging tech with the stars. 🚀🌌 Cyberpunk soul in a cosmic shell.",
        "Capturing starlight, one pixel at a time. Digital nomad in the Andromeda sector.",
        "Quantum computing enthusiast. Solving the universe's most complex puzzles.",
        "Living for the view of a supernova. Energy collector and nebula mapper.",
        "Cosmic DJ. Mixing the sounds of the void for your listening pleasure. 🎵🪐",
        "Space pirate turned galaxy architect. Building a better future for all explorers."
    )

    private val galaxyNameSuffixes = listOf(
        "Nexus", "Sanctuary", "Voyager", "Labyrinth", "Suite", "Zone", "Outpost", "Lattice", "Core", "Valley",
        "Station", "Abyss", "Dome", "Matrix", "Ridge", "Apex", "Sphere", "Cluster", "Pillar", "Delta"
    )

    val dummyUserProfiles = names.mapIndexed { i, name ->
        val userId = "user_seed_$i"
        UserProfile(
            userId = userId,
            displayName = name,
            username = name.lowercase() + "_cosmic",
            galaxyName = "$name ${galaxyNameSuffixes[i % galaxyNameSuffixes.size]}",
            bio = bioTemplates[i % bioTemplates.size],
            photoUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=$name",
            bannerUrl = "https://images.unsplash.com/photo-${1464802686167 + i}-b939a6910659?q=80&w=1000",
            location = "Sector ${i + 1}, Quadrant ${"ABCD"[i % 4]}",
            vibe = listOf("Futuristic", "Cosmic", "Neon", "Minimal", "Void", "Solar", "Lunar", "Nebula").random(),
            interests = listOf("Space", "AI", "Tech", "Art", "Design", "Gaming").shuffled().take(3),
            followerCount = (1000..50000).random(),
            followingCount = (100..2000).random(),
            postCount = (10..300).random(),
            energyPoints = (500..10000).random(),
            isVerified = i % 5 == 0,
            joinedAt = System.currentTimeMillis() - (i * 86400000L * 30) // Months ago
        )
    }

    val dummyUsers = dummyUserProfiles.map { 
        DummyUser(it.userId, it.displayName, it.galaxyName, "⭐", 0xFFDAA520L, it.photoUrl ?: "") 
    }

    val dummyPosts = dummyUserProfiles.mapIndexed { i, profile ->
        CosmicPost(
            id = "seed_post_$i",
            authorId = profile.userId,
            authorName = profile.displayName,
            authorAvatarUrl = profile.photoUrl,
            authorGalaxyName = profile.galaxyName,
            text = "Broadcast from ${profile.galaxyName}: ${getCosmicPostText(i)}",
            mediaUrls = if (i % 2 == 0) listOf("https://picsum.photos/seed/kivi_$i/800/600") else emptyList(),
            mediaType = if (i % 2 == 0) MediaType.IMAGE else MediaType.TEXT,
            planetStyle = PlanetStyle.values()[i % PlanetStyle.values().size],
            planetColor = (0xFF000000..0xFFFFFFFF).random(),
            reactionCount = (10..5000).random(),
            commentCount = (5..200).random(),
            repostCount = (2..100).random(),
            viewCount = (100..100000).random(),
            timestamp = System.currentTimeMillis() - (i * 3600000L)
        )
    }

    private fun getCosmicPostText(index: Int): String {
        val texts = listOf(
            "Just captured a high-res scan of the local nebula. The detail is breathtaking. 🌌",
            "Stabilizing the energy core today. My galaxy is reaching peak resonance. ✨",
            "Searching for a companion star for my binary system. Any volunteers? 📡",
            "The silence between galaxies is where the real exploration happens. 🛸",
            "Upgraded my cosmic engine to Mark VII. Next stop: The Great Attractor! 🚀",
            "Found a cache of ancient data crystals in the asteroid belt. Decrypting now. 💎",
            "My central orb is pulsing with a strange new rhythm. Is a pulsar nearby? 💫",
            "The light from a thousand suns is reflecting off my new element. Beautiful. 💎",
            "Launching a deep-space probe to the neighboring cluster. Godspeed. 🛰️",
            "Building a dyson sphere around my inner sun. Energy levels are off the charts! ⚡"
        )
        return texts[index % texts.size]
    }

    val dummyPulseSignals = dummyUserProfiles.take(10).mapIndexed { i, profile ->
        CosmicPost(
            id = "seed_pulse_$i",
            authorId = profile.userId,
            authorName = profile.displayName,
            authorAvatarUrl = profile.photoUrl,
            text = "Live Pulse: ${profile.displayName} is active in ${profile.galaxyName}!",
            mediaUrls = listOf("https://picsum.photos/seed/pulse_$i/400/800"),
            mediaType = MediaType.IMAGE,
            isPulseSignal = true,
            expiresAt = System.currentTimeMillis() + 86400000
        )
    }

    val dummyComments = dummyPosts.take(5).associate { post ->
        post.id to listOf(
            PostComment(
                id = "comment_${post.id}_1",
                postId = post.id,
                authorId = dummyUserProfiles.random().userId,
                authorName = dummyUserProfiles.random().displayName,
                text = "Incredible discovery! I'll be orbiting your galaxy for a closer look. 🪐",
                timestamp = System.currentTimeMillis() - 1800000
            )
        )
    }

    data class DummyUser(
        val uid: String, val name: String,
        val galaxyName: String, val emoji: String,
        val color: Long, val avatarUrl: String
    )
}
