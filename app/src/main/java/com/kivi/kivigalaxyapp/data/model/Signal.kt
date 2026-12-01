package com.kivi.kivigalaxyapp.data.model

import androidx.compose.ui.graphics.Color
import com.kivi.kivigalaxyapp.ui.theme.*

data class Signal(
    val id: String = "",
    val type: SignalType = SignalType.VISIT,
    val fromUserId: String = "",
    val fromUserName: String = "",
    val fromAvatarUrl: String? = null,
    val galaxyName: String = "",
    val emoji: String? = null,
    val thoughtContent: String? = null,
    val positionX: Float = 0.5f,
    val positionY: Float = 0.5f,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

enum class SignalType {
    VISIT,
    REACTION,
    THOUGHT_DROP,
    COLLABORATION_INVITE,
    ENERGY_MILESTONE,
    FOLLOW,
    MENTION
}

val SignalType.icon: String get() = when (this) {
    SignalType.VISIT -> "👁"
    SignalType.REACTION -> "✨"
    SignalType.THOUGHT_DROP -> "💭"
    SignalType.COLLABORATION_INVITE -> "🌌"
    SignalType.ENERGY_MILESTONE -> "⚡"
    SignalType.FOLLOW -> "🪐"
    SignalType.MENTION -> "@"
}

val SignalType.badgeColor: Color get() = when (this) {
    SignalType.VISIT -> NebulaPurple
    SignalType.REACTION -> Color(0xFFFF6B35)
    SignalType.THOUGHT_DROP -> CyberCyan
    SignalType.COLLABORATION_INVITE -> CosmicMagenta
    SignalType.ENERGY_MILESTONE -> Color(0xFFFFD700)
    SignalType.FOLLOW -> Color(0xFF00E5FF)
    SignalType.MENTION -> Color(0xFF7B2FFF)
}

fun SignalType.buildMessage(signal: Signal): String = when (this) {
    SignalType.VISIT -> "${signal.fromUserName} visited your galaxy"
    SignalType.REACTION -> "${signal.fromUserName} dropped ${signal.emoji} in your galaxy"
    SignalType.THOUGHT_DROP -> "${signal.fromUserName} left a thought: \"${signal.thoughtContent?.take(40)}...\""
    SignalType.COLLABORATION_INVITE -> "${signal.fromUserName} invited you to build a shared galaxy"
    SignalType.ENERGY_MILESTONE -> "Your galaxy reached ${signal.galaxyName} energy tier! ⚡"
    SignalType.FOLLOW -> "${signal.fromUserName} entered orbit around your galaxy"
    SignalType.MENTION -> "${signal.fromUserName} mentioned you in their universe"
}
