package com.kivi.kivigalaxyapp.ui.search.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple
import com.kivi.kivigalaxyapp.ui.theme.PurpleGlow
import com.kivi.kivigalaxyapp.ui.theme.StarGray

@Composable
fun VibeFilterRow(
    selectedVibe: String?,
    onVibeSelected: (String?) -> Unit
) {
    val vibes = listOf("Futuristic", "Minimal", "Creative", "Chaotic")

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            VibeChipFilter(
                label = "All",
                isSelected = selectedVibe == null,
                onClick = { onVibeSelected(null) }
            )
        }
        items(vibes) { vibe ->
            VibeChipFilter(
                label = vibe,
                isSelected = selectedVibe == vibe,
                onClick = { onVibeSelected(if (selectedVibe == vibe) null else vibe) }
            )
        }
    }
}

@Composable
fun VibeChipFilter(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy),
        label = "chip_scale"
    )
    Box(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(20.dp))
            .drawBehind {
                if (isSelected) {
                    drawRoundRect(NebulaPurple.copy(0.5f), cornerRadius = CornerRadius(20.dp.toPx()))
                    drawRoundRect(PurpleGlow.copy(0.7f), cornerRadius = CornerRadius(20.dp.toPx()),
                        style = Stroke(1.dp.toPx()))
                } else {
                    drawRoundRect(Color(0x22FFFFFF), cornerRadius = CornerRadius(20.dp.toPx()))
                    drawRoundRect(Color(0x33FFFFFF), cornerRadius = CornerRadius(20.dp.toPx()),
                        style = Stroke(0.5.dp.toPx()))
                }
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = if (isSelected) PurpleGlow else StarGray
        )
    }
}
