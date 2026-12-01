package com.kivi.kivigalaxyapp.ui.onboarding.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun GlowButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "PressScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "GlowTransition")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowAlpha"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.4f,
        label = "ContentAlpha"
    )

    val buttonColor = if (enabled) CyberCyan else Color.Gray

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = contentAlpha
            }
            .height(56.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .drawBehind {
                val cornerRadius = CornerRadius(28.dp.toPx())
                
                // Base fill
                drawRoundRect(
                    color = DeepSpace,
                    cornerRadius = cornerRadius
                )

                if (enabled) {
                    // Inner gradient
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            0f to CyberCyan.copy(alpha = 0.2f),
                            0.5f to Color.Transparent,
                            1f to NebulaPurple.copy(alpha = 0.2f)
                        ),
                        cornerRadius = cornerRadius
                    )

                    // Outer animated glow borders
                    drawRoundRect(
                        color = CyberCyan.copy(alpha = glowAlpha),
                        cornerRadius = cornerRadius,
                        style = Stroke(width = 8.dp.toPx())
                    )
                    drawRoundRect(
                        color = CyberCyan.copy(alpha = 0.25f),
                        cornerRadius = cornerRadius,
                        style = Stroke(width = 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = CyberCyan.copy(alpha = 0.7f),
                        cornerRadius = cornerRadius,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                } else {
                    drawRoundRect(
                        color = Color.Gray.copy(alpha = 0.3f),
                        cornerRadius = cornerRadius,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = KiviTypography.titleLarge.copy(
                color = buttonColor,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
