package com.kivi.kivigalaxyapp.ui.galaxy.components

import android.app.ActivityManager
import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.*

@Composable
fun HyperSpaceBackground(
    modifier: Modifier = Modifier,
    offset: Offset = Offset.Zero, // Parallax offset
    intensity: Float = 1.0f   // 0.0=minimal(low-end devices) 1.0=full
) {
    // Detect device performance tier on first composition
    val context = LocalContext.current
    val adjustedIntensity = remember {
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE)
                as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager.getMemoryInfo(memInfo)
        val ramGB = memInfo.totalMem / (1024f * 1024f * 1024f)
        if (ramGB < 3f) intensity * 0.5f else intensity
    }

    Box(modifier = modifier.fillMaxSize()) {
        Layer1_DeepSpaceGradient()
        Layer2_NebulaClouds(adjustedIntensity, offset * 0.4f)
        Layer3_StarField(adjustedIntensity, offset * 0.8f)
        Layer4_GalaxySpiral(adjustedIntensity, offset * 0.2f)
        if (adjustedIntensity > 0.4f) Layer5_BlackHole(offset * 0.3f)
        Layer6_DistantPlanets(adjustedIntensity, offset * 0.6f)
        Layer7_MeteorShower(adjustedIntensity, offset)
        Layer8_CosmicDust(adjustedIntensity, offset * 0.9f)
        Layer9_AuroraEdges(adjustedIntensity)
    }
}

@Composable
private fun Layer1_DeepSpaceGradient() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0D1030),
                    Color(0xFF060818),
                    Color(0xFF020410),
                    Color(0xFF000000)
                ),
                center = Offset(size.width * 0.5f, size.height * 0.38f),
                radius = size.maxDimension * 0.85f
            )
        )
    }
}

@Composable
private fun Layer2_NebulaClouds(intensity: Float, offset: Offset) {
    val t = rememberInfiniteTransition(label = "nebula")

    data class Cloud(
        val nx: Float, val ny: Float, val r: Float,
        val color: Color, val driftMs: Int, val range: Float,
        val alphaMs: Int, val phase: Int
    )

    val clouds = remember {
        listOf(
            Cloud(0.12f, 0.18f, 0.38f, Color(0xFF6A1BB0), 13000, 0.055f, 9000, 0),
            Cloud(0.78f, 0.12f, 0.29f, Color(0xFF006E8A), 16000, 0.040f, 11000, 2800),
            Cloud(0.88f, 0.62f, 0.33f, Color(0xFFAD1457), 12000, 0.048f, 7500, 1500),
            Cloud(0.08f, 0.78f, 0.26f, Color(0xFF283593), 15000, 0.050f, 9500, 4000),
            Cloud(0.55f, 0.92f, 0.22f, Color(0xFF4A148C), 11000, 0.035f, 8000, 3500)
        )
    }

    clouds.forEachIndexed { i, c ->
        val dx by t.animateFloat(
            -c.range, c.range,
            infiniteRepeatable(tween(c.driftMs, easing = FastOutSlowInEasing),
                RepeatMode.Reverse, StartOffset(c.phase)),
            label = "ndx$i"
        )
        val dy by t.animateFloat(
            -c.range * 0.55f, c.range * 0.55f,
            infiniteRepeatable(tween((c.driftMs * 1.4f).toInt(), easing = FastOutSlowInEasing),
                RepeatMode.Reverse, StartOffset(c.phase + 1200)),
            label = "ndy$i"
        )
        val alpha by t.animateFloat(
            0.035f * intensity, 0.11f * intensity,
            infiniteRepeatable(tween(c.alphaMs, easing = FastOutSlowInEasing),
                RepeatMode.Reverse, StartOffset(c.phase + 600)),
            label = "na$i"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = (c.nx + dx) * size.width + offset.x
            val cy = (c.ny + dy) * size.height + offset.y
            val r  = c.r * size.minDimension
            repeat(6) { j ->
                drawCircle(
                    c.color.copy(alpha = alpha / (j + 1f)),
                    radius = r * (1f - j * 0.1f),
                    center = Offset(cx + j * r * 0.07f, cy + j * r * 0.04f)
                )
            }
        }
    }
}

@Composable
private fun Layer3_StarField(intensity: Float, offset: Offset) {
    val t = rememberInfiniteTransition(label = "stars")

    data class Star(
        val x: Float, val y: Float, val r: Float,
        val baseAlpha: Float, val twinkleMs: Int,
        val phase: Int, val isBright: Boolean
    )

    val stars = remember {
        val rng = java.util.Random(0xDEADBEEF)
        (0 until 160).map {
            val bright = rng.nextFloat() < 0.07f
            Star(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                r = if (bright) rng.nextFloat() * 2.2f + 1.5f
                    else rng.nextFloat() * 1.1f + 0.3f,
                baseAlpha = rng.nextFloat() * 0.45f + 0.3f,
                twinkleMs = 1400 + rng.nextInt(2800),
                phase = rng.nextInt(3000),
                isBright = bright
            )
        }
    }

    val twinklers = stars.filter { it.isBright || it.baseAlpha > 0.62f }
    val animatedAlphas = twinklers.map { s ->
        t.animateFloat(
            s.baseAlpha * 0.35f, s.baseAlpha,
            infiniteRepeatable(tween(s.twinkleMs, easing = FastOutSlowInEasing),
                RepeatMode.Reverse, StartOffset(s.phase)),
            label = "sa${s.hashCode()}"
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        var ti = 0
        stars.forEach { s ->
            val isTwinkle = s.isBright || s.baseAlpha > 0.62f
            val alpha = if (isTwinkle && ti < animatedAlphas.size)
                animatedAlphas[ti++].value * intensity
            else s.baseAlpha * intensity

            val color = if (s.isBright) Color(0xFFE8F4FF).copy(alpha)
            else Color.White.copy(alpha)

            drawCircle(color, s.r.dp.toPx(),
                Offset(s.x * size.width + offset.x, s.y * size.height + offset.y))

            // Diffraction cross for bright stars
            if (s.isBright && alpha > 0.45f) {
                val spike = s.r * 4.5f
                val cx = s.x * size.width + offset.x
                val cy = s.y * size.height + offset.y
                val spikeColor = color.copy(alpha * 0.35f)
                drawLine(spikeColor, Offset(cx - spike, cy), Offset(cx + spike, cy), 0.5.dp.toPx())
                drawLine(spikeColor, Offset(cx, cy - spike), Offset(cx, cy + spike), 0.5.dp.toPx())
            }
        }
    }
}

@Composable
private fun Layer4_GalaxySpiral(intensity: Float, offset: Offset) {
    val t = rememberInfiniteTransition(label = "spiral")
    val rotation by t.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(28000, easing = LinearEasing)),
        label = "spiral_r"
    )

    // Pre-compute 320 spiral particles — seeded, never recalculates
    val particles = remember {
        val rng = java.util.Random(0xCAFEBABE)
        (0 until 320).map {
            val arm = it % 3
            val step = (it / 3f) / 106f      // 0→1
            val baseAngle = step * 780f + arm * 120f
            Triple(step, baseAngle, rng.nextFloat())
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width  * 0.5f + offset.x
        val cy = size.height * 0.44f + offset.y

        particles.forEach { (step, baseAngle, noise) ->
            val angle = Math.toRadians((baseAngle + rotation).toDouble())
            val r   = step * 0.44f
            val px  = cx + r * size.width  * cos(angle).toFloat()
            val py  = cy + r * size.height * 0.52f * sin(angle).toFloat()

            val brightness = (1f - step * 1.7f).coerceIn(0f, 1f)
            val alpha = (brightness * 0.55f + noise * 0.18f) * intensity * 0.75f

            val particleColor = when {
                step < 0.08f -> Color(0xFFFFFFFF).copy(alpha)      // White hot core
                step < 0.18f -> Color(0xFF00E5FF).copy(alpha)      // Cyan inner arms
                step < 0.30f -> Color(0xFF7B2FFF).copy(alpha)      // Purple mid
                else         -> Color(0xFFE040FB).copy(alpha * 0.6f) // Magenta outer
            }

            val pRadius = ((2.8f - step * 4.2f).coerceAtLeast(0.3f)).dp.toPx()
            drawCircle(particleColor, pRadius, Offset(px, py))
        }

        // Bright core glow
        drawCircle(
            Brush.radialGradient(
                listOf(
                    Color.White.copy(0.75f),
                    Color(0xFF00E5FF).copy(0.45f),
                    Color(0xFF7B2FFF).copy(0.15f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = 35.dp.toPx()
            ),
            radius = 35.dp.toPx(),
            center = Offset(cx, cy)
        )
    }
}

@Composable
private fun Layer5_BlackHole(offset: Offset) {
    val t = rememberInfiniteTransition(label = "bh")
    val diskRot by t.animateFloat(0f, 360f,
        infiniteRepeatable(tween(7000, easing = LinearEasing)), label = "bh_d")
    val warp by t.animateFloat(0.88f, 1.12f,
        infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse), label = "bh_w")
    val coronaAlpha by t.animateFloat(0.25f, 0.55f,
        infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing),
            RepeatMode.Reverse), label = "bh_ca")

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Position: lower-left, feels distant
        val bhx = size.width  * 0.11f + offset.x
        val bhy = size.height * 0.80f + offset.y
        val bhR = 24.dp.toPx()

        // Gravitational lensing rings — warped space distortion
        for (ring in 1..6) {
            drawCircle(
                color = Color(0xFF00E5FF).copy(alpha = 0.025f * (7 - ring)),
                radius = bhR * (1.6f + ring * 0.65f) * warp,
                center = Offset(bhx, bhy),
                style = Stroke(width = 0.6.dp.toPx())
            )
        }

        // Accretion disk — ellipse with sweep gradient
        val diskRx = bhR * 3.8f
        val diskRy = bhR * 0.55f
        drawOval(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFFF8F00).copy(0.0f),
                    Color(0xFFFF8F00).copy(0.45f),
                    Color(0xFFFFFFFF).copy(0.65f),
                    Color(0xFFFFF9C4).copy(0.35f),
                    Color(0xFFFF8F00).copy(0.15f),
                    Color(0xFFFF8F00).copy(0.0f)
                ),
                center = Offset(bhx, bhy)
            ),
            topLeft = Offset(bhx - diskRx, bhy - diskRy),
            size   = Size(diskRx * 2f, diskRy * 2f),
            style  = Stroke(width = 3.5.dp.toPx())
        )

        // Event horizon — pure black
        drawCircle(Color.Black, bhR, Offset(bhx, bhy))

        // Photon sphere corona
        drawCircle(
            color = Color(0xFFFF6D00).copy(coronaAlpha),
            radius = bhR * 1.2f,
            center = Offset(bhx, bhy),
            style = Stroke(1.2.dp.toPx())
        )
    }
}

@Composable
private fun Layer6_DistantPlanets(intensity: Float, offset: Offset) {
    val t = rememberInfiniteTransition(label = "dp")

    data class Planet(
        val nx: Float, val ny: Float, val r: Float,
        val bodyColor: Color, val atmosphereColor: Color,
        val ringColor: Color?, val bandColor: Color?,
        val driftMs: Int, val driftRange: Float, val phase: Int
    )

    val planets = remember {
        listOf(
            Planet(0.87f, 0.20f, 18f, Color(0xFF3949AB), Color(0xFF7986CB),
                Color(0xFF9FA8DA), null, 22000, 0.007f, 0),
            Planet(0.04f, 0.52f, 13f, Color(0xFFBF360C), Color(0xFFE64A19),
                null, Color(0xFF5D4037), 26000, 0.006f, 5000),
            Planet(0.93f, 0.70f, 24f, Color(0xFF1B5E20), Color(0xFF2E7D32),
                Color(0xFF81C784), null, 19000, 0.008f, 2500),
            Planet(0.48f, 0.04f,  9f, Color(0xFF880E4F), Color(0xFFAD1457),
                null, null, 32000, 0.005f, 7000),
            Planet(0.02f, 0.30f, 10f, Color(0xFF006064), Color(0xFF00838F),
                null, null, 28000, 0.006f, 3500)
        )
    }

    planets.forEachIndexed { i, p ->
        val dy by t.animateFloat(
            -p.driftRange, p.driftRange,
            infiniteRepeatable(tween(p.driftMs, easing = FastOutSlowInEasing),
                RepeatMode.Reverse, StartOffset(p.phase)), label = "pdy$i"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val px = p.nx * size.width + offset.x
            val py = (p.ny + dy) * size.height + offset.y
            val r  = p.r.dp.toPx()

            // Atmosphere halo
            drawCircle(p.atmosphereColor.copy(0.07f * intensity),
                r * 1.7f, Offset(px, py))

            // Planet sphere — radial gradient, light from top-left
            drawCircle(
                Brush.radialGradient(
                    listOf(p.atmosphereColor.copy(0.9f), p.bodyColor, p.bodyColor.copy(0.3f)),
                    Offset(px - r * 0.32f, py - r * 0.32f), r * 1.3f
                ), r, Offset(px, py)
            )

            // Equatorial bands
            if (p.bandColor != null) {
                for (band in 0..2) {
                    val bandY = py - r * 0.2f + band * r * 0.2f
                    drawLine(p.bandColor.copy(0.25f),
                        Offset(px - r, bandY), Offset(px + r, bandY),
                        strokeWidth = (r * 0.12f))
                }
            }

            // Highlight
            drawCircle(Color.White.copy(0.15f),
                r * 0.22f, Offset(px - r * 0.32f, py - r * 0.3f))

            // Saturn-style rings
            if (p.ringColor != null) {
                drawOval(p.ringColor.copy(0.40f),
                    Offset(px - r * 2.3f, py - r * 0.28f),
                    Size(r * 4.6f, r * 0.56f),
                    style = Stroke(width = 1.8.dp.toPx()))
                drawOval(p.ringColor.copy(0.20f),
                    Offset(px - r * 2.8f, py - r * 0.34f),
                    Size(r * 5.6f, r * 0.68f),
                    style = Stroke(width = 0.8.dp.toPx()))
            }
        }
    }
}

@Composable
private fun Layer7_MeteorShower(intensity: Float, offset: Offset) {
    if (intensity < 0.3f) return

    data class Meteor(
        val sx: Float, val sy: Float,
        val angle: Float, val speed: Float,
        val length: Float, var progress: Float = 0f,
        val color: Color, val width: Float
    )

    val meteors = remember { mutableStateListOf<Meteor>() }

    // Spawn loop — new meteor every 3–9 seconds
    LaunchedEffect(Unit) {
        val rng = java.util.Random()
        while (true) {
            delay((3000L + rng.nextInt(6000)).toLong())
            if (meteors.size < 4) {
                meteors.add(Meteor(
                    sx     = rng.nextFloat() * 0.65f + 0.05f,
                    sy     = rng.nextFloat() * 0.25f,
                    angle  = 18f + rng.nextFloat() * 35f,
                    speed  = 0.00065f + rng.nextFloat() * 0.0007f,
                    length = 0.055f + rng.nextFloat() * 0.11f,
                    color  = listOf(
                        Color.White,
                        Color(0xFF00E5FF),
                        Color(0xFFFFEB3B),
                        Color(0xFFFFCCBC)
                    )[rng.nextInt(4)],
                    width  = 0.8f + rng.nextFloat() * 1.0f
                ))
            }
        }
    }

    // Frame loop — advance progress each frame
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis {
                val toRemove = mutableListOf<Meteor>()
                for (i in meteors.indices) {
                    val m = meteors[i]
                    val nextProgress = m.progress + m.speed * 16f
                    if (nextProgress >= 1.3f) {
                        toRemove.add(m)
                    } else {
                        meteors[i] = m.copy(progress = nextProgress)
                    }
                }
                meteors.removeAll(toRemove)
            }
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        meteors.forEach { m ->
            val rad = Math.toRadians(m.angle.toDouble())
            val hx = m.sx + m.progress * cos(rad).toFloat() * 0.85f
            val hy = m.sy + m.progress * sin(rad).toFloat() * 0.85f
            val tx = hx - m.length * cos(rad).toFloat()
            val ty = hy - m.length * sin(rad).toFloat()

            val alpha = when {
                m.progress < 0.12f -> (m.progress / 0.12f) * intensity
                m.progress > 0.75f -> ((1.3f - m.progress) / 0.55f).coerceAtLeast(0f) * intensity
                else               -> 1f * intensity
            }.coerceIn(0f, 1f)

            // Gradient tail
            drawLine(
                brush = Brush.linearGradient(
                    listOf(m.color.copy(alpha * 0.88f), m.color.copy(0f)),
                    Offset(hx * size.width + offset.x, hy * size.height + offset.y),
                    Offset(tx * size.width + offset.x, ty * size.height + offset.y)
                ),
                start = Offset(hx * size.width + offset.x, hy * size.height + offset.y),
                end   = Offset(tx * size.width + offset.x, ty * size.height + offset.y),
                strokeWidth = m.width.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Bright head
            drawCircle(m.color.copy(alpha * 0.95f),
                (m.width * 1.4f).dp.toPx(),
                Offset(hx * size.width + offset.x, hy * size.height + offset.y))
        }
    }
}

@Composable
private fun Layer8_CosmicDust(intensity: Float, offset: Offset) {
    if (intensity < 0.4f) return
    val t = rememberInfiniteTransition(label = "dust")

    data class DustParticle(
        val x: Float,
        val y: Float,
        val r: Float,
        val alpha: Float,
        val dur: Int,
        val phase: Int,
        val color: Color
    )

    val particles = remember {
        val rng = java.util.Random(0xFACEFEED)
        (0 until 80).map {
            DustParticle(
                x     = rng.nextFloat(),
                y     = rng.nextFloat(),
                r     = rng.nextFloat() * 1.4f + 0.25f,
                alpha = rng.nextFloat() * 0.12f + 0.025f,
                dur   = 9000 + rng.nextInt(13000),
                phase = rng.nextInt(9000),
                color = listOf(
                    Color(0xFF7986CB), Color(0xFF80DEEA),
                    Color(0xFFCE93D8), Color(0xFF90CAF9)
                )[rng.nextInt(4)]
            )
        }
    }

    // Only animate every 3rd particle to keep GPU load low
    val animatedIndexes = remember { particles.indices.filter { it % 3 == 0 } }
    val drifts = animatedIndexes.map { i ->
        val p = particles[i]
        t.animateFloat(-0.018f, 0.018f,
            infiniteRepeatable(tween(p.dur), RepeatMode.Reverse, StartOffset(p.phase)),
            label = "dust${p.hashCode()}")
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        var ai = 0
        particles.forEachIndexed { i, p ->
            val dx = if (i % 3 == 0 && ai < drifts.size) drifts[ai++].value else 0f
            drawCircle(
                p.color.copy(p.alpha * intensity),
                p.r.dp.toPx(),
                Offset((p.x + dx) * size.width + offset.x, p.y * size.height + offset.y)
            )
        }
    }
}

@Composable
private fun Layer9_AuroraEdges(intensity: Float) {
    val t = rememberInfiniteTransition(label = "aurora")
    val wave by t.animateFloat(0.025f, 0.085f,
        infiniteRepeatable(tween(6500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse), label = "aurora_a")
    val hue by t.animateFloat(0f, 1f,
        infiniteRepeatable(tween(18000, easing = LinearEasing)), label = "aurora_h")

    val shiftedColor = Color(
        red   = (0.0f + hue * 0.3f).coerceIn(0f, 1f),
        green = (0.8f - hue * 0.3f).coerceIn(0f, 1f),
        blue  = (0.9f + hue * 0.1f).coerceIn(0f, 1f),
        alpha = (wave * intensity).coerceIn(0f, 1f)
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Top aurora
        drawRect(Brush.verticalGradient(
            listOf(
                Color(0xFF00E5FF).copy(wave * intensity * 0.9f),
                Color(0xFF7B2FFF).copy(wave * intensity * 0.45f),
                Color.Transparent
            ), 0f, size.height * 0.15f
        ))
        // Bottom edge
        drawRect(Brush.verticalGradient(
            listOf(Color.Transparent, shiftedColor),
            size.height * 0.90f, size.height
        ))
        // Left edge
        drawRect(Brush.horizontalGradient(
            listOf(Color(0xFF3F51B5).copy(wave * intensity * 0.3f), Color.Transparent),
            0f, size.width * 0.06f
        ))
    }
}
