package com.kivi.kivigalaxyapp.ui.avatar.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.avatar.AvatarBuilderUiState
import com.kivi.kivigalaxyapp.ui.avatar.AvatarBuilderViewModel
import com.kivi.kivigalaxyapp.ui.profile.settings.CosmicSwitch
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun SpaceFxPanel(uiState: AvatarBuilderUiState, viewModel: AvatarBuilderViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cosmic Aura
        item {
            SpaceFxCategory("Cosmic Aura", "✨") {
                val auras = listOf(
                    -1 to "None",
                    0 to "Cyan Glow",
                    1 to "Purple Nebula",
                    2 to "Golden Star",
                    3 to "Cosmic Fire",
                    4 to "Void Dark",
                    5 to "Aurora Wave"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(auras) { (idx, label) ->
                        SpaceFxChip(
                            label      = label,
                            isSelected = uiState.config.cosmicAura == idx,
                            color      = when (idx) {
                                0 -> CyberCyan; 1 -> NebulaPurple; 2 -> Color(0xFFFFD700)
                                3 -> Color(0xFFFF6D00); 4 -> Color(0xFF1A1A2E)
                                5 -> Color(0xFF00E676); else -> StarGray
                            },
                            onClick = { viewModel.update { it.copy(cosmicAura = idx) } }
                        )
                    }
                }

                // Aura colour picker
                if (uiState.config.cosmicAura >= 0) {
                    Spacer(Modifier.height(10.dp))
                    Text("Aura Colour", fontSize = 12.sp, color = StarGray)
                    Spacer(Modifier.height(8.dp))
                    ColorSwatchRow(
                        colours  = listOf(CyberCyan, NebulaPurple, CosmicMagenta,
                            Color(0xFFFFD700), Color(0xFF00E676), Color(0xFFFF6D00)),
                        selected = Color(uiState.config.auraColor),
                        onSelect = { viewModel.update { c -> c.copy(auraColor = it.value.toLong()) } }
                    )
                }
            }
        }

        // Toggles
        item {
            SpaceFxCategory("Space Accessories", "🪐") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SpaceFxToggle("Space Helmet 🪖",
                        uiState.config.spaceHelmet) {
                        viewModel.update { it.copy(spaceHelmet = !it.spaceHelmet) } }
                    SpaceFxToggle("Orbital Ring 💫",
                        uiState.config.orbitalRing) {
                        viewModel.update { it.copy(orbitalRing = !it.orbitalRing) } }
                    SpaceFxToggle("Stardust Particles ⭐",
                        uiState.config.stardustEffect) {
                        viewModel.update { it.copy(stardustEffect = !it.stardustEffect) } }
                    SpaceFxToggle("Nebula Cloud 🌌",
                        uiState.config.nebulaCloud) {
                        viewModel.update { it.copy(nebulaCloud = !it.nebulaCloud) } }
                }
            }
        }

        // Ring colour (when orbital ring is on)
        if (uiState.config.orbitalRing) {
            item {
                SpaceFxCategory("Ring Colour", "💫") {
                    ColorSwatchRow(
                        colours  = listOf(CyberCyan, NebulaPurple, CosmicMagenta,
                            Color(0xFFFFD700), Color.White, Color(0xFF00E676)),
                        selected = Color(uiState.config.ringColor),
                        onSelect = { viewModel.update { c -> c.copy(ringColor = it.value.toLong()) } }
                    )
                }
            }
        }
    }
}

@Composable
fun SpaceFxCategory(title: String, icon: String, content: @Composable () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(icon, fontSize = 14.sp)
            Text(title, style = MaterialTheme.typography.labelSmall, color = StarGray)
        }
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
fun SpaceFxChip(label: String, isSelected: Boolean, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .drawBehind {
                if (isSelected) {
                    drawRoundRect(color.copy(0.2f), cornerRadius = CornerRadius(20.dp.toPx()))
                    drawRoundRect(color, cornerRadius = CornerRadius(20.dp.toPx()), style = Stroke(1.dp.toPx()))
                } else {
                    drawRoundRect(Color(0x11FFFFFF), cornerRadius = CornerRadius(20.dp.toPx()))
                }
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, fontSize = 12.sp, color = if (isSelected) color else StarGray)
    }
}

@Composable
fun SpaceFxToggle(label: String, isOn: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .drawBehind {
                drawRoundRect(if (isOn) CyberCyan.copy(0.08f) else Color(0x10FFFFFF),
                    cornerRadius = CornerRadius(12.dp.toPx()))
            }
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = StarWhite)
        CosmicSwitch(checked = isOn, onCheckedChange = { onToggle() })
    }
}
