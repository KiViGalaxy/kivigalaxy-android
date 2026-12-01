package com.kivi.kivigalaxyapp.data.model

import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.UUID

@IgnoreExtraProperties
data class GalaxyPost(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val type: PostType = PostType.THOUGHT_PLANET,
    val content: String = "",
    val mediaUrls: List<String> = emptyList(),
    val mood: String? = null,
    val planetStyle: PlanetStyle = PlanetStyle.ROCKY,
    val planetColorHex: Long = 0xFF7B2FFF,
    val orbitalDistance: Float = 0.5f,
    val orbitalAngle: Float = 0f,
    val reactionCount: Int = 0,
    val visitorCount: Int = 0,
    val isPublic: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

enum class PostType(val label: String, val icon: String) {
    THOUGHT_PLANET("Thought", "💭"),
    MEMORY_NEBULA("Memory", "📸"),
    MOOD_STAR("Mood", "⭐"),
    IDEA_COMET("Idea", "☄️"),
    LINK_PORTAL("Link", "🌀"),
    AUDIO_PULSAR("Audio", "🎵"),
    POLL_ASTEROID("Poll", "🪨"),
    MILESTONE_SUPERNOVA("Milestone", "💥")
}

fun PostType.energyGain(): Int = when (this) {
    PostType.THOUGHT_PLANET -> 10
    PostType.MEMORY_NEBULA -> 20
    PostType.MOOD_STAR -> 5
    PostType.IDEA_COMET -> 15
    PostType.LINK_PORTAL -> 12
    PostType.AUDIO_PULSAR -> 18
    PostType.POLL_ASTEROID -> 10
    PostType.MILESTONE_SUPERNOVA -> 50
}
