package com.kivi.kivigalaxyapp.ui.core.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.data.model.*
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun CustomiseTab(
    currentTheme: GalaxyTheme,
    onThemeChanged: (GalaxyTheme) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionLabel("Galaxy Theme")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ThemeId.values()) { themeId ->
                    ThemePresetChip(
                        themeId = themeId,
                        isSelected = currentTheme.id == themeId,
                        onClick = { onThemeChanged(currentTheme.copy(id = themeId)) }
                    )
                }
            }
        }

        item {
            SectionLabel("Space Background")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(BackgroundStyle.values()) { style ->
                    BackgroundStyleChip(style, currentTheme.backgroundStyle == style) {
                        onThemeChanged(currentTheme.copy(backgroundStyle = style))
                    }
                }
            }
        }

        item {
            SectionLabel("Star Density")
            Slider(
                value = currentTheme.particleDensity,
                onValueChange = { onThemeChanged(currentTheme.copy(particleDensity = it)) },
                colors = SliderDefaults.colors(
                    thumbColor = CyberCyan,
                    activeTrackColor = CyberCyan,
                    inactiveTrackColor = Color(0x33FFFFFF)
                )
            )
        }

        item {
            SectionLabel("Orb Glow Colour")
            val colors = listOf(
                CyberCyan, NebulaPurple, CosmicMagenta,
                Color(0xFF00E676), Color(0xFFFFD700), Color(0xFFFF5252)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(colors) { color ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (Color(currentTheme.orbColor) == color) 2.dp else 0.dp,
                                color = Color.White, shape = CircleShape
                            )
                            .clickable { onThemeChanged(currentTheme.copy(orbColor = color.value.toLong())) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = StarGray,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun ThemePresetChip(themeId: ThemeId, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) NebulaPurple.copy(0.4f) else Color(0x1AFFFFFF))
            .border(1.dp, if (isSelected) CyberCyan else Color.Transparent, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(themeId.displayName, color = if (isSelected) StarWhite else StarGray, fontSize = 14.sp)
    }
}

@Composable
private fun BackgroundStyleChip(style: BackgroundStyle, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) NebulaPurple.copy(0.4f) else Color(0x1AFFFFFF))
            .border(1.dp, if (isSelected) CyberCyan else Color.Transparent, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(style.name, color = if (isSelected) StarWhite else StarGray, fontSize = 12.sp)
    }
}
