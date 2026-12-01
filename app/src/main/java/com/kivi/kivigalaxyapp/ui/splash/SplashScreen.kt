package com.kivi.kivigalaxyapp.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.R
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.DeepSpace
import com.kivi.kivigalaxyapp.ui.theme.NunitoFamily
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.SpaceNavy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    destination: String?,
    onSplashComplete: (String) -> Unit
) {
    // Animation phases
    val particleProgress = remember { Animatable(0f) }
    val logoAlpha        = remember { Animatable(0f) }
    val logoScale        = remember { Animatable(0.8f) }
    val taglineProgress  = remember { Animatable(0f) }
    val ringScale        = remember { Animatable(0f) }
    val exitAlpha        = remember { Animatable(1f) }

    // Infinite transition for effects
    val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")
    
    // Pulsing Glow (Neon Aura)
    val glowIntensity by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neon_aura_pulse"
    )

    // Spiral rotation
    val spiralRotation by infiniteTransition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(20000, easing = LinearEasing)),
        label = "spiral_rotation"
    )

    LaunchedEffect(Unit) {
        // Phase 1: particles fly in
        launch {
            particleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(800, easing = FastOutSlowInEasing)
            )
        }
        delay(600)

        // Phase 2: Logo Staggered Entrance
        launch {
            logoAlpha.animateTo(1f, tween(600))
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 1000,
                    easing = CubicBezierEasing(0.42f, -0.1f, 0.58f, 1.2f)
                )
            )
        }

        // Orbital rings expand
        launch {
            ringScale.animateTo(
                targetValue = 1f, 
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness    = Spring.StiffnessLow
                )
            )
        }

        delay(800)

        // Phase 3: Tagline types itself
        taglineProgress.animateTo(1f, tween(700, easing = LinearEasing))

        // Signal that entrance animations are complete
        delay(500) 
    }

    // Hand-off logic: Exit only when animations are done AND destination is known
    LaunchedEffect(destination, taglineProgress.value) {
        if (destination != null && taglineProgress.value == 1f) {
            exitAlpha.animateTo(0f, tween(600))
            onSplashComplete(destination)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = exitAlpha.value }
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepSpace, SpaceNavy, Color.Black)
                )
            )
    ) {
        // ── DYNAMIC STARS ───────────────────────────────────────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rng = java.util.Random(0xDEAD)
            repeat(120) {
                drawCircle(
                    Color.White.copy(alpha = rng.nextFloat() * .6f + .1f),
                    radius = rng.nextFloat() * 1.5f + .3f,
                    center = Offset(rng.nextFloat() * size.width, rng.nextFloat() * size.height)
                )
            }
        }

        // ── GALAXY SPIRAL ───────────────────────────────────────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width  * .5f
            val cy = size.height * .42f
            repeat(200) {
                val arm   = it % 3
                val t     = (it / 3f) / 66f
                val angle = Math.toRadians((t * 720 + arm * 120 + spiralRotation).toDouble())
                val r     = t * .35f
                val px    = cx + r * size.width  * cos(angle).toFloat()
                val py    = cy + r * size.height * .5f * sin(angle).toFloat()
                val alpha = ((1f - t * 1.8f).coerceIn(0f, 1f) * .4f)
                val color = if (t < .15f) CyberCyan else if (t < .28f) Color(0xFF7B2FFF) else Color(0xFFE040FB)
                drawCircle(color.copy(alpha), (2f - t * 3f).coerceAtLeast(.3f).dp.toPx(), Offset(px, py))
            }
        }

        // ── LOGO & NEON AURA ────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.Center)
                .offset(y = (-40).dp),
            contentAlignment = Alignment.Center
        ) {
            // Neon Aura Glow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = logoAlpha.value * glowIntensity
                        scaleX = logoScale.value * 1.2f
                        scaleY = logoScale.value * 1.2f
                    }
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(CyberCyan.copy(alpha = 0.4f), Color.Transparent),
                                center = center,
                                radius = size.minDimension / 2f
                            )
                        )
                    }
            )

            // Official Logo
            Image(
                painter = painterResource(id = R.drawable.ic_kivigalaxy_roundic),
                contentDescription = "KiviGalaxy Logo",
                modifier = Modifier
                    .size(120.dp)
                    .graphicsLayer {
                        alpha = logoAlpha.value
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                    }
            )
        }

        // ── ORBITAL RINGS ────────────────────────────────────────────
        Canvas(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.Center)
                .offset(y = (-40).dp)
                .graphicsLayer { 
                    scaleX = ringScale.value
                    scaleY = ringScale.value 
                    rotationZ = spiralRotation * 0.5f
                }
        ) {
            listOf(
                Triple(size.width * .6f, 0.2f, floatArrayOf(10f, 10f)),
                Triple(size.width * .8f, 0.15f, floatArrayOf(5f, 15f)),
                Triple(size.width * 1.0f, 0.1f, floatArrayOf(2f, 20f))
            ).forEach { (r, alpha, dash) ->
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(CyberCyan.copy(alpha), Color.Transparent, CyberCyan.copy(alpha))
                    ),
                    radius = r / 2f,
                    style  = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(dash)
                    )
                )
            }
        }

        // ── APP NAME ─────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 100.dp)
                .graphicsLayer { alpha = logoAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "KiviGalaxy",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp
            )

            Spacer(Modifier.height(12.dp))

            val tagline = "Own Your Universe"
            val charCount = (taglineProgress.value * tagline.length).toInt()
            Text(
                text = tagline.take(charCount),
                style = MaterialTheme.typography.titleLarge,
                color = CyberCyan.copy(.85f),
                fontFamily = NunitoFamily,
                letterSpacing = 2.sp
            )
        }

        // ── VERSION ──────────────────────────────────────────────────
        Text(
            text = "PREMIUM EDITION · v1.2",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(.3f),
            letterSpacing = 1.5.sp
        )
    }
}
