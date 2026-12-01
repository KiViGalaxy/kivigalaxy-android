package com.kivi.kivigalaxyapp.ui.avatar.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import com.kivi.kivigalaxyapp.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AvatarOrbPreview(config: AvatarConfig, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "preview")
    val ringRotation by infiniteTransition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(10000, easing = LinearEasing)), label = "ring_r"
    )
    val auraPulse by infiniteTransition.animateFloat(
        0.85f, 1.0f,
        infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "aura"
    )
    val stardustRot by infiniteTransition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "dust"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Cosmic aura effect
        if (config.cosmicAura >= 0) {
            val auraColor = Color(config.auraColor)
            Canvas(modifier = Modifier.size(220.dp)) {
                repeat(4) { i ->
                    drawCircle(
                        auraColor.copy((.18f - i * .04f) * auraPulse),
                        size.minDimension * (.45f + i * .12f)
                    )
                }
            }
        }

        // Stardust orbit particles
        if (config.stardustEffect) {
            Canvas(modifier = Modifier
                .size(200.dp)
                .graphicsLayer { rotationZ = stardustRot }
            ) {
                val rng = java.util.Random(42L)
                repeat(12) { i ->
                    val angle = Math.toRadians((i * 30).toDouble())
                    val r = size.minDimension * .46f
                    drawCircle(
                        Color(0xFFFFD700).copy(.6f + rng.nextFloat() * .4f),
                        (1.5f + rng.nextFloat() * 1.5f).dp.toPx(),
                        Offset(
                            size.width / 2f + r * cos(angle).toFloat(),
                            size.height / 2f + r * sin(angle).toFloat()
                        )
                    )
                }
            }
        }

        // Nebula cloud behind orb
        if (config.nebulaCloud) {
            Canvas(modifier = Modifier.size(200.dp)) {
                repeat(6) { i ->
                    drawCircle(
                        NebulaPurple.copy(0.06f),
                        size.minDimension * (.3f + i * .08f),
                        Offset(
                            size.width * (.4f + i * .03f),
                            size.height * (.45f + i * .02f)
                        )
                    )
                }
            }
        }

        // Orbital ring
        if (config.orbitalRing) {
            Canvas(
                modifier = Modifier
                    .size(175.dp)
                    .graphicsLayer { rotationZ = ringRotation; rotationX = 68f }
            ) {
                drawOval(
                    color   = Color(config.ringColor).copy(0.65f),
                    topLeft = Offset(0f, size.height * .38f),
                    size    = Size(size.width, size.height * .24f),
                    style   = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 4f))
                    )
                )
            }
        }

        // The orb sphere
        Box(
            modifier = Modifier
                .size(140.dp)
                .drawBehind {
                    // Orb base background
                    val bgColors = when (config.orbBackground) {
                        0 -> listOf(Color(0xFF060D20), Color(0xFF0A1230))
                        1 -> listOf(NebulaPurple.copy(0.7f), Color(0xFF1A0A2E))
                        2 -> listOf(CyberCyan.copy(0.5f),    Color(0xFF051A1A))
                        3 -> listOf(Color(0xFF0A1628), Color(0xFF151F40))
                        4 -> listOf(Color(0xFF003322), Color(0xFF004433))
                        else -> listOf(Color.Black, Color(0xFF050714))
                    }
                    drawCircle(Brush.radialGradient(bgColors))

                    // Highlight
                    drawCircle(
                        Color.White.copy(0.10f),
                        size.minDimension * .22f,
                        Offset(size.width * .30f, size.height * .25f)
                    )

                    // Rim light
                    drawCircle(CyberCyan.copy(0.4f), style = Stroke(1.5.dp.toPx()))

                    // Secondary rim
                    drawCircle(CyberCyan.copy(0.10f), style = Stroke(5.dp.toPx()))
                }
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // The avatar character
            AvatarRenderer(
                config   = config,
                modifier = Modifier.fillMaxSize(0.78f)
            )

            // Space helmet overlay
            if (config.spaceHelmet) {
                SpaceHelmetOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
fun SpaceHelmetOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.45f
        val cx = size.width / 2f
        val cy = size.height * 0.35f

        // Glass visor
        drawCircle(
            Brush.linearGradient(
                listOf(Color.White.copy(0.3f), Color.White.copy(0.05f), Color.Transparent),
                Offset(cx - r, cy - r), Offset(cx + r, cy + r)
            ),
            r, Offset(cx, cy)
        )
        
        // Rim
        drawCircle(
            Color.White.copy(0.6f),
            r, Offset(cx, cy),
            style = Stroke(2.dp.toPx())
        )
        
        // Reflection
        drawOval(
            Color.White.copy(0.2f),
            Offset(cx - r * 0.6f, cy - r * 0.7f),
            Size(r * 0.5f, r * 0.2f),
            alpha = 0.5f
        )
    }
}
