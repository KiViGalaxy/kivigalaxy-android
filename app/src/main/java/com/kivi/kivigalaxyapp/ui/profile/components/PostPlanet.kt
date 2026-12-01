package com.kivi.kivigalaxyapp.ui.profile.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.PlanetStyle
import com.kivi.kivigalaxyapp.data.model.MediaType
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PostPlanet(post: CosmicPost, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "planet_${post.id}")

    val bob by infiniteTransition.animateFloat(
        initialValue = -4f, targetValue = 4f,
        animationSpec = infiniteRepeatable(
            tween(2500 + (post.id.hashCode() % 800), easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ), label = "bob"
    )

    val glow by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "planet_glow"
    )

    val planetColor = Color(post.planetColor)
    val planetSize = when (post.mediaType) {
        MediaType.TEXT -> 52.dp
        MediaType.IMAGE -> 64.dp
        MediaType.VIDEO -> 64.dp
        MediaType.MULTI -> 72.dp
        else -> 52.dp
    }

    Box(
        modifier = modifier
            .offset(y = bob.dp)
            .size(planetSize)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (post.mediaType) {
                MediaType.TEXT -> drawRockyPlanet(planetColor, post.planetStyle)
                MediaType.IMAGE -> drawNebulaPlanet(planetColor)
                MediaType.MULTI -> drawSupernova(planetColor, glow)
                else -> drawRockyPlanet(planetColor, post.planetStyle)
            }
        }

        if (post.mediaType == MediaType.VIDEO) {
            Text("▶", fontSize = 16.sp, color = Color.White.copy(0.7f))
        }
    }
}

private fun DrawScope.drawRockyPlanet(color: Color, style: PlanetStyle) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(color.copy(0.9f), color.copy(0.4f), color.copy(0.15f)),
            center = Offset(size.width * 0.35f, size.height * 0.3f),
            radius = size.minDimension * 0.75f
        )
    )
    // Craters
    drawCircle(color.darken(0.2f).copy(0.3f),
        radius = size.minDimension * 0.08f,
        center = Offset(size.width * 0.6f, size.height * 0.4f))
    drawCircle(color.darken(0.3f).copy(0.3f),
        radius = size.minDimension * 0.05f,
        center = Offset(size.width * 0.4f, size.height * 0.65f))
    // Highlight
    drawCircle(Color.White.copy(0.2f),
        radius = size.minDimension * 0.18f,
        center = Offset(size.width * 0.3f, size.height * 0.28f))
}

private fun DrawScope.drawNebulaPlanet(color: Color) {
    for (i in 0..5) {
        drawCircle(
            color = color.copy(alpha = 0.15f + i * 0.05f),
            radius = size.minDimension * (0.5f - i * 0.05f),
            center = Offset(
                size.width * (0.4f + i * 0.04f),
                size.height * (0.45f + i * 0.03f)
            )
        )
    }
}

private fun DrawScope.drawSupernova(color: Color, pulse: Float) {
    for (i in 0..7) {
        val angle = Math.toRadians((i * 45).toDouble())
        drawLine(
            color = color.copy(alpha = 0.7f * pulse),
            start = Offset(size.width / 2f, size.height / 2f),
            end = Offset(
                size.width / 2f + size.width * 0.45f * cos(angle).toFloat(),
                size.height / 2f + size.height * 0.45f * sin(angle).toFloat()
            ),
            strokeWidth = (3 - i * 0.2f).dp.toPx()
        )
    }
    drawCircle(color, radius = size.minDimension * 0.22f)
}

private fun Color.darken(factor: Float) = Color(
    (red * (1 - factor)).coerceIn(0f, 1f),
    (green * (1 - factor)).coerceIn(0f, 1f),
    (blue * (1 - factor)).coerceIn(0f, 1f),
    alpha
)
