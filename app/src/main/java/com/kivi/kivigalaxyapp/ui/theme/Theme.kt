package com.kivi.kivigalaxyapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    secondary = NebulaPurple,
    tertiary = CosmicMagenta,
    background = DeepSpace,
    surface = SpaceNavy,
    onPrimary = DeepSpace,
    onSecondary = StarWhite,
    onTertiary = StarWhite,
    onBackground = StarWhite,
    onSurface = StarWhite,
)

@Composable
fun KiviGalaxyTheme(
    darkTheme: Boolean = true, // Force dark theme for the galaxy vibe
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KiviTypography,
        content = content
    )
}
