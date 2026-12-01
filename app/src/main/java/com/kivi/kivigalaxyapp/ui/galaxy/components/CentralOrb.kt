package com.kivi.kivigalaxyapp.ui.galaxy.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.PurpleGlow
import kotlin.math.cos
import kotlin.math.sin

/**
 * A professionally designed, futuristic "Sun" that serves as the heart of the Galaxy.
 * It features interactive plasma flares, holographic rings, and dynamic pulsing.
 */
@Composable
fun CentralOrb(
    avatarUrl: String?,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "stellar_core_system")
    var isInteracting by remember { mutableStateOf(false) }
    
    // Core pulse animation
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isInteracting) 1.15f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isInteracting) 1000 else 3000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    // Plasma rotation
    val plasmaRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plasma_rotation"
    )

    // Solar flare intensity
    val flareAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flare_alpha"
    )

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isInteracting = true
                        tryAwaitRelease()
                        isInteracting = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // 1. Far-reaching Solar Corona (Background Glow)
        Box(
            modifier = Modifier
                .size(180.dp)
                .graphicsLayer {
                    scaleX = pulseScale * 1.2f
                    scaleY = pulseScale * 1.2f
                }
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CyberCyan.copy(alpha = 0.3f * flareAlpha),
                                PurpleGlow.copy(alpha = 0.1f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension / 1.5f
                        )
                    )
                }
        )

        // 2. Interactive Solar Flares (Plasma Arcs)
        Canvas(
            modifier = Modifier
                .size(140.dp)
                .graphicsLayer { rotationZ = plasmaRotation }
        ) {
            val flareCount = 8
            for (i in 0 until flareCount) {
                val angle = (i * (360f / flareCount)) * (Math.PI / 180f).toFloat()
                val startRadius = size.minDimension * 0.35f
                val endRadius = size.minDimension * (0.45f + (0.1f * flareAlpha))
                
                val start = Offset(
                    center.x + cos(angle) * startRadius,
                    center.y + sin(angle) * startRadius
                )
                val end = Offset(
                    center.x + cos(angle) * endRadius,
                    center.y + sin(angle) * endRadius
                )

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(CyberCyan, Color.Transparent),
                        start = start,
                        end = end
                    ),
                    start = start,
                    end = end,
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // 3. Holographic Orbital Rings
        repeat(2) { index ->
            val rotationDir = if (index == 0) 1f else -1.2f
            val ringRotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f * rotationDir,
                animationSpec = infiniteRepeatable(
                    animation = tween(10000 + (index * 5000), easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "ring_rotation_$index"
            )

            Canvas(
                modifier = Modifier
                    .size(130.dp + (index * 20).dp)
                    .graphicsLayer { 
                        rotationZ = ringRotation 
                        rotationX = 60f
                    }
            ) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            CyberCyan.copy(alpha = 0.1f),
                            CyberCyan.copy(alpha = 0.6f),
                            CyberCyan.copy(alpha = 0.1f)
                        )
                    ),
                    radius = size.minDimension / 2f,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f))
                    )
                )
            }
        }

        // 4. The Stellar Core (Sun Body)
        Box(
            modifier = Modifier
                .size(90.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    shadowElevation = 20f
                    shape = CircleShape
                    clip = true
                }
                .drawBehind {
                    // Deep plasma base
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF001A25), Color(0xFF004D61))
                        )
                    )
                    
                    // Internal Heat Glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CyberCyan.copy(alpha = 0.4f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.8f
                        )
                    )

                    // Surface "Solar" details (Holographic rim)
                    drawCircle(
                        color = CyberCyan.copy(alpha = 0.3f),
                        radius = size.minDimension * 0.48f,
                        style = Stroke(width = 2.dp.toPx())
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Display Avatar if available, otherwise just the beautiful Sun core
            if (avatarUrl != null) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "User Avatar",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .graphicsLayer { alpha = 0.85f },
                    contentScale = ContentScale.Crop
                )
            } else {
                // If no avatar, we show a professional glowing core detail
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(0.2f), Color.Transparent),
                            radius = size.minDimension * 0.3f
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF050714)
@Composable
fun CentralOrbPreview() {
    CentralOrb(avatarUrl = null)
}
