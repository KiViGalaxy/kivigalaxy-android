package com.kivi.kivigalaxyapp.ui.onboarding.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.kivi.kivigalaxyapp.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GalaxyBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "GalaxyTransition")
    
    // Rotation for the spiral
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RotationAngle"
    )

    // Twinkle animation for stars
    val twinkleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "TwinkleAlpha"
    )

    // Pre-calculate stars to avoid regeneration on recomposition
    val stars = remember {
        List(120) {
            Star(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 2f + 0.8f,
                alpha = Random.nextFloat() * 0.5f + 0.4f,
                twinkles = Random.nextFloat() < 0.3f
            )
        }
    }

    // Pre-calculate spiral particles
    val particles = remember {
        val list = mutableListOf<SpiralParticle>()
        val arms = 3
        val particlesPerArm = 200
        for (arm in 0 until arms) {
            val armOffset = (arm * 360f / arms)
            for (i in 0 until particlesPerArm) {
                val progress = i.toFloat() / particlesPerArm
                val radius = progress * 400f // Max radius
                val angle = progress * 720f + armOffset // Spiral effect
                
                list.add(
                    SpiralParticle(
                        radius = radius,
                        angle = angle,
                        size = (1f - progress) * 4f + 1.5f,
                        colorType = when {
                            radius < 100f -> 0 // Cyan
                            radius < 250f -> 1 // Blend Cyan-Purple
                            else -> 2 // Purple-Magenta
                        }
                    )
                )
            }
        }
        list
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)

        // Layer 1: Background Solid Fill
        drawRect(color = DeepSpace)

        // Layer 1.5: Subtle Radial Gradient
        drawCircle(
            brush = Brush.radialGradient(
                0f to NebulaPurple.copy(alpha = 0.15f),
                1f to Color.Transparent,
                center = center,
                radius = size.width
            ),
            center = center,
            radius = size.width
        )

        // Layer 2: Star Field
        stars.forEach { star ->
            val alpha = if (star.twinkles) twinkleAlpha * star.alpha else star.alpha
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = star.size,
                center = Offset(star.x * size.width, star.y * size.height)
            )
        }

        // Layer 3: Nebula Galaxy Spiral
        rotate(rotationAngle, pivot = center) {
            particles.forEach { particle ->
                val radian = Math.toRadians(particle.angle.toDouble())
                val x = center.x + particle.radius * cos(radian).toFloat()
                val y = center.y + particle.radius * sin(radian).toFloat()
                
                val color = when (particle.colorType) {
                    0 -> CyberCyan
                    1 -> {
                        val lerp = (particle.radius - 100f) / 150f
                        lerpColor(CyberCyan, NebulaPurple, lerp)
                    }
                    else -> {
                        val lerp = (particle.radius - 250f) / 150f
                        lerpColor(NebulaPurple, CosmicMagenta, lerp)
                    }
                }

                drawCircle(
                    color = color.copy(alpha = (1f - (particle.radius / 450f)).coerceIn(0.1f, 1f)),
                    radius = particle.size,
                    center = Offset(x, y)
                )
            }
            
            // Core Glow
            drawCircle(
                brush = Brush.radialGradient(
                    0f to Color.White,
                    0.5f to CyberCyan.copy(alpha = 0.5f),
                    1f to Color.Transparent,
                    center = center,
                    radius = 80f
                ),
                radius = 80f,
                center = center
            )
        }
    }
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * f,
        green = start.green + (end.green - start.green) * f,
        blue = start.blue + (end.blue - start.blue) * f,
        alpha = start.alpha + (end.alpha - start.alpha) * f
    )
}

data class Star(val x: Float, val y: Float, val size: Float, val alpha: Float, val twinkles: Boolean)
data class SpiralParticle(val radius: Float, val angle: Float, val size: Float, val colorType: Int)
