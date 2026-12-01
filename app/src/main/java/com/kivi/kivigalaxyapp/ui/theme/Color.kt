package com.kivi.kivigalaxyapp.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Backgrounds
val DeepSpace = Color(0xFF050714)         // near-black background
val SpaceNavy = Color(0xFF0A0E2A)         // secondary dark
val NebulaVoid = Color(0xFF08091E)        // darkest layer

// Accent — Cyan/Teal galaxy glow
val CyberCyan = Color(0xFF00E5FF)         // primary teal glow
val CyanSoft = Color(0xFF1DE9B6)          // secondary teal
val CyanDim = Color(0xFF0097A7)           // muted teal

// Accent — Purple nebula
val NebulaPurple = Color(0xFF7B2FFF)      // deep purple
val PurpleVibrant = Color(0xFFAA44FF)     // mid purple
val PurpleGlow = Color(0xFFCC88FF)        // light purple glow

// Accent — Magenta
val CosmicMagenta = Color(0xFFE040FB)     // magenta accent

// UI elements
val GlassWhite = Color(0xFFFFFFFF)
val GlassWhite70 = Color(0xB3FFFFFF)      // 70% white
val GlassWhite40 = Color(0x66FFFFFF)      // 40% white
val GlassDark = Color(0x33FFFFFF)         // glass card fill
val GlassBorder = Color(0x44FFFFFF)       // glass card border

// Text
val StarWhite = Color(0xFFFFFFFF)
val StarWhiteSoft = Color(0xCCFFFFFF)
val StarGray = Color(0x99FFFFFF)

object KiviGradients {
    val Cyber = Brush.linearGradient(
        colors = listOf(CyberCyan, NebulaPurple)
    )
    
    val Premium = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFD700), Color(0xFFFF8C00))
    )
    
    val Nebula = Brush.radialGradient(
        colors = listOf(NebulaPurple.copy(0.4f), Color.Transparent)
    )
}
