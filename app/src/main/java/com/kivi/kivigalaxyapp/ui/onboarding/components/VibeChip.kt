package com.kivi.kivigalaxyapp.ui.onboarding.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun VibeChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ScaleAnimation"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "PulseTransition")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .then(
                if (isSelected) {
                    Modifier
                        .background(
                            Brush.radialGradient(
                                colors = listOf(CyberCyan, NebulaPurple)
                            )
                        )
                        .border(1.dp, CyberCyan.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                } else {
                    Modifier
                        .background(GlassDark)
                        .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                }
            )
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .drawBehind {
                if (isSelected) {
                    // Outer glow ring
                    drawRoundRect(
                        color = CyberCyan.copy(alpha = pulseAlpha),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (isSelected) {
                // Glowing orb visual above text
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color.White, CyberCyan, Color.Transparent)
                            ),
                            shape = CircleShape
                        )
                        .padding(bottom = 4.dp)
                )
            }
            Text(
                text = text,
                style = KiviTypography.bodyMedium.copy(
                    color = if (isSelected) Color.White else StarWhiteSoft,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp
                )
            )
        }
    }
}

