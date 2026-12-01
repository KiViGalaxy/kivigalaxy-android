package com.kivi.kivigalaxyapp.ui.feed.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan

@Composable
fun ReactionOrbPicker(
    currentReaction  : String?,
    onReactionSelected: (String) -> Unit
) {
    val reactions = listOf("⭐","🌌","🔥","💫","🪐","⚡","🌠")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRoundRect(Color(0xEE050714),
                    cornerRadius = CornerRadius(28.dp.toPx()))
                drawRoundRect(Color(0x44FFFFFF),
                    cornerRadius = CornerRadius(28.dp.toPx()),
                    style = Stroke(1.dp.toPx()))
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        reactions.forEach { emoji ->
            val isSelected = emoji == currentReaction
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.35f else 1f,
                animationSpec = spring(Spring.DampingRatioMediumBouncy),
                label = "r_scale"
            )

            Box(
                modifier = Modifier
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .size(44.dp)
                    .drawBehind {
                        if (isSelected) {
                            drawCircle(CyberCyan.copy(0.25f),
                                radius = size.minDimension * 0.55f)
                        }
                    }
                    .clickable { onReactionSelected(emoji) },
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 26.sp)
            }
        }
    }
}
