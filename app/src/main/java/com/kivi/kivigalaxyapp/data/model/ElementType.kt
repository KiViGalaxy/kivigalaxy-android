package com.kivi.kivigalaxyapp.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class ElementType(
    val label: String,
    val color: Color,
    val glowColor: Color,
    val icon: ImageVector,
    val energyGain: Int
) {
    THOUGHT("Thought", Color(0xFF7B2FFF), Color(0xFFAA44FF), Icons.Default.Edit, 10),
    MEMORY("Memory", Color(0xFF2979FF), Color(0xFF00E5FF), Icons.Default.CameraAlt, 15),
    IDEA("Idea Node", Color(0xFF00BCD4), Color(0xFF1DE9B6), Icons.Default.Lightbulb, 20),
    LINK("Link Portal", Color(0xFFAA44FF), Color(0xFFE040FB), Icons.Default.Link, 12),
    MEDIA("Media Cluster", Color(0xFF880E4F), Color(0xFFE91E63), Icons.Default.PlayArrow, 25)
}
