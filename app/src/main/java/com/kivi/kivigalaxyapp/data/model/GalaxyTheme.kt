package com.kivi.kivigalaxyapp.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class GalaxyTheme(
    val id: ThemeId = ThemeId.FUTURISTIC,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.DEEP_SPACE,
    val particleDensity: Float = 0.7f,
    val orbColor: Long = 0xFF00E5FF,
    val orbRingStyle: RingStyle = RingStyle.DASHED,
    val connectionLineColor: Long = 0xFF00E5FF,
    val glowIntensity: Float = 0.8f,
    val spiralSpeed: Float = 0.5f
)

enum class ThemeId(val displayName: String) {
    FUTURISTIC("Futuristic"),
    MINIMAL("Minimal"),
    NEON("Neon"),
    COSMIC("Cosmic"),
    VOID("Void"),
    AURORA("Aurora"),
    SOLAR("Solar"),
    NEBULA("Nebula")
}

enum class BackgroundStyle {
    DEEP_SPACE,
    NEBULA_CLOUD,
    AURORA,
    STARFIELD,
    VOID,
    COSMIC_DUST
}

enum class RingStyle { DASHED, SOLID, DOUBLE, DOTTED, NONE }
