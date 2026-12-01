package com.kivi.kivigalaxyapp.ui.avatar.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.hilt.navigation.compose.hiltViewModel
import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import com.kivi.kivigalaxyapp.ui.avatar.AvatarBuilderViewModel

@Composable
fun AvatarRenderer(
    configId: String? = null,
    config: AvatarConfig? = null,
    modifier: Modifier = Modifier
) {
    var displayConfig by remember { mutableStateOf(config ?: AvatarConfig()) }
    
    if (configId != null && config == null) {
        val viewModel: AvatarBuilderViewModel = hiltViewModel()
        LaunchedEffect(configId) {
            viewModel.loadConfigById(configId)?.let {
                displayConfig = it
            }
        }
    } else if (config != null) {
        displayConfig = config
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawAvatarBody(displayConfig)
            drawAvatarNeck(displayConfig)
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawAvatarHead(displayConfig)
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawAvatarHairBack(displayConfig)
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawAvatarFaceFeatures(displayConfig)
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawAvatarHairFront(displayConfig)
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawAvatarAccessories(displayConfig)
        }
    }
}

private val SKIN_TONES = listOf(
    Color(0xFFFDDBB4),  // 0: Very light
    Color(0xFFF1C27D),  // 1: Light
    Color(0xFFE0AC69),  // 2: Medium
    Color(0xFFC68642),  // 3: Tan
    Color(0xFF8D5524),  // 4: Brown
    Color(0xFF4A2912)   // 5: Deep
)

private val HAIR_COLOURS = listOf(
    Color(0xFF1A1A1A),  // Black
    Color(0xFF3B1F0A),  // Dark brown
    Color(0xFF6B3A1F),  // Brown
    Color(0xFFD4A853),  // Blonde
    Color(0xFFB03A2E),  // Red
    Color(0xFF9E9E9E),  // Grey
    Color(0xFFF5F5F5),  // White
    Color(0xFF8B4513),  // Auburn
    Color(0xFF2F4F4F),  // Dark teal
    Color(0xFF191970),  // Midnight blue
    Color(0xFF00E5FF),  // Cosmic cyan ✦
    Color(0xFF7B2FFF),  // Nebula purple ✦
    Color(0xFFE040FB),  // Galaxy pink ✦
    Color(0xFFFFD700),  // Star gold ✦
    Color(0xFF00E676),  // Void green ✦
    Color(0xFFFF6D00)   // Solar orange ✦
)

private fun DrawScope.drawAvatarBody(config: AvatarConfig) {
    val outfit1  = Color(config.outfitColor1)
    val outfit2  = Color(config.outfitColor2)
    val cx = size.width  / 2f
    val bodyTop  = size.height * 0.64f
    val bodyW    = size.width  * (0.42f + config.bodyType * 0.04f)

    val path = Path().apply {
        moveTo(cx - bodyW * 0.5f, bodyTop)
        lineTo(cx + bodyW * 0.5f, bodyTop)
        lineTo(cx + bodyW * 0.6f, size.height)
        lineTo(cx - bodyW * 0.6f, size.height)
        close()
    }

    drawPath(path, outfit1)

    when (config.outfitStyle % 4) {
        0 -> { /* Clean */ }
        1 -> {
            for (i in 0..3) {
                drawLine(outfit2.copy(0.4f),
                    Offset(cx - bodyW * 0.5f, bodyTop + i * 12f),
                    Offset(cx + bodyW * 0.5f, bodyTop + i * 12f),
                    2f)
            }
        }
        2 -> {
            drawOval(outfit2, Offset(cx - 14f, bodyTop - 4f), Size(28f, 14f))
        }
        3 -> {
            val vnPath = Path().apply {
                moveTo(cx - 10f, bodyTop)
                lineTo(cx, bodyTop + 16f)
                lineTo(cx + 10f, bodyTop)
            }
            drawPath(vnPath, outfit2, style = Stroke(2f))
        }
    }
}

private fun DrawScope.drawAvatarNeck(config: AvatarConfig) {
    val skin = SKIN_TONES.getOrElse(config.skinTone) { SKIN_TONES[2] }
    val cx = size.width / 2f
    val neckW = size.width * 0.12f
    val headCy = size.height * 0.30f
    val bodyTop = size.height * 0.64f
    
    drawRect(
        color = skin.darken(0.05f),
        topLeft = Offset(cx - neckW / 2f, headCy + 10f),
        size = Size(neckW, bodyTop - headCy - 5f)
    )
}

private fun DrawScope.drawAvatarHead(config: AvatarConfig) {
    val skin = SKIN_TONES.getOrElse(config.skinTone) { SKIN_TONES[2] }
    val cx   = size.width  / 2f
    val headCy   = size.height * 0.30f
    val headW    = size.width  * 0.38f
    val headH    = size.height * 0.32f

    val (rx, ry, _) = when (config.faceShape % 6) {
        0 -> Triple(headW * 0.48f, headH * 0.52f, 0f)     // Round
        1 -> Triple(headW * 0.44f, headH * 0.56f, 0f)     // Oval
        2 -> Triple(headW * 0.50f, headH * 0.48f, 0f)     // Square-ish
        3 -> Triple(headW * 0.46f, headH * 0.54f, -0.04f) // Heart
        4 -> Triple(headW * 0.42f, headH * 0.58f, 0.02f)  // Long
        else -> Triple(headW * 0.47f, headH * 0.51f, 0f)  // Diamond
    }

    drawOval(skin, Offset(cx - rx, headCy - ry), Size(rx * 2f, ry * 2f))

    drawOval(
        Brush.radialGradient(
            listOf(Color.Transparent, skin.copy(0f),
                skin.darken(0.08f).copy(0.3f)),
            Offset(cx, headCy),
            rx * 1.2f
        ),
        Offset(cx - rx, headCy - ry), Size(rx * 2f, ry * 2f)
    )
}

private fun Color.darken(factor: Float) = Color(
    (red * (1 - factor)).coerceIn(0f, 1f),
    (green * (1 - factor)).coerceIn(0f, 1f),
    (blue * (1 - factor)).coerceIn(0f, 1f),
    alpha
)

private fun DrawScope.drawAvatarFaceFeatures(config: AvatarConfig) {
    val skin  = SKIN_TONES.getOrElse(config.skinTone) { SKIN_TONES[2] }
    val cx    = size.width  / 2f
    val headCy= size.height * 0.30f
    val headW = size.width  * 0.38f

    val eyeColors = listOf(
        Color(0xFF5D3A1A),  // Brown
        Color(0xFF3A7A3A),  // Green
        Color(0xFF2A5E8A),  // Blue
        Color(0xFF888888),  // Grey
        Color(0xFF8B4513),  // Hazel
        Color(0xFF1A1A1A),  // Black
        Color(0xFF00E5FF),  // Cosmic cyan ✦
        Color(0xFF7B2FFF),  // Nebula purple ✦
        Color(0xFFFFD700),  // Star gold ✦
        Color(0xFF00E676)   // Void green ✦
    )
    val eyeColor = eyeColors.getOrElse(config.eyeColor) { eyeColors[0] }

    val eyeY  = headCy - headW * 0.06f
    val eyeLx = cx - headW * 0.22f
    val eyeRx = cx + headW * 0.22f

    repeat(2) { side ->
        val eyeX = if (side == 0) eyeLx else eyeRx
        drawOval(Color.White,
            Offset(eyeX - 8f, eyeY - 5.5f),
            Size(16f, 11f))
        drawCircle(eyeColor, 5f, Offset(eyeX, eyeY))
        drawCircle(Color.Black, 3f, Offset(eyeX, eyeY))
        drawCircle(Color.White.copy(0.7f), 1.2f,
            Offset(eyeX + 1.5f, eyeY - 1.5f))
    }

    val browY = eyeY - 11f
    val browColor = HAIR_COLOURS.getOrElse(config.hairColor) { Color(0xFF1A1A1A) }
    repeat(2) { side ->
        val browX = if (side == 0) eyeLx else eyeRx
        val flip  = if (side == 0) -1f else 1f
        when (config.eyebrowShape % 4) {
            0 -> drawLine(browColor, Offset(browX - 9f, browY + flip * 1f),
                    Offset(browX + 9f, browY - flip * 1f), 2.5f)
            1 -> { 
                val path = Path().apply {
                    moveTo(browX - 9f, browY + 2f)
                    quadraticBezierTo(browX, browY - 4f,
                        browX + 9f, browY + 2f)
                }
                drawPath(path, browColor, style = Stroke(2.5f))
            }
            2 -> { 
                drawRoundRect(browColor,
                    Offset(browX - 9f, browY - 1.5f),
                    Size(18f, 3f), CornerRadius(1.5f))
            }
            3 -> { 
                drawLine(browColor,
                    Offset(browX - 9f, browY + flip * 2f),
                    Offset(browX + 9f, browY - flip * 2f), 1.5f)
            }
        }
    }

    val noseY = headCy + headW * 0.08f
    when (config.noseShape % 4) {
        0 -> {
            drawCircle(skin.darken(0.06f), 3f, Offset(cx - 3f, noseY))
            drawCircle(skin.darken(0.06f), 3f, Offset(cx + 3f, noseY))
        }
        1 -> {
            val nosePath = Path().apply {
                moveTo(cx, noseY - 8f)
                quadraticBezierTo(cx + 8f, noseY, cx + 5f, noseY + 3f)
                moveTo(cx, noseY - 8f)
                quadraticBezierTo(cx - 8f, noseY, cx - 5f, noseY + 3f)
            }
            drawPath(nosePath, skin.darken(0.1f), style = Stroke(1.5f))
        }
        else -> {}
    }

    val mouthY = headCy + headW * 0.20f
    when (config.mouthShape % 5) {
        0 -> { 
            val smilePath = Path().apply {
                moveTo(cx - 9f, mouthY)
                quadraticBezierTo(cx, mouthY + 7f, cx + 9f, mouthY)
            }
            drawPath(smilePath, skin.darken(0.25f), style = Stroke(2f))
        }
        1 -> { 
            drawLine(skin.darken(0.2f),
                Offset(cx - 8f, mouthY), Offset(cx + 8f, mouthY),
                2f)
        }
        2 -> { 
            val openPath = Path().apply {
                moveTo(cx - 10f, mouthY - 2f)
                quadraticBezierTo(cx, mouthY + 9f, cx + 10f, mouthY - 2f)
                close()
            }
            drawPath(openPath, Color.White.copy(0.9f))
            drawPath(openPath, skin.darken(0.2f), style = Stroke(1.5f))
        }
        3 -> { 
            val smirkPath = Path().apply {
                moveTo(cx - 8f, mouthY + 2f)
                quadraticBezierTo(cx, mouthY, cx + 10f, mouthY - 3f)
            }
            drawPath(smirkPath, skin.darken(0.22f), style = Stroke(2f))
        }
        4 -> { 
            val widePath = Path().apply {
                moveTo(cx - 12f, mouthY)
                quadraticBezierTo(cx, mouthY + 10f, cx + 12f, mouthY)
            }
            drawPath(widePath, skin.darken(0.25f), style = Stroke(2.5f))
        }
    }
}

private fun DrawScope.drawAvatarHairBack(config: AvatarConfig) {
    val hairColor = HAIR_COLOURS.getOrElse(config.hairColor) { HAIR_COLOURS[0] }
    val cx = size.width / 2f
    val headTop = size.height * 0.09f
    val headW   = size.width  * 0.38f

    when (config.hairStyle % 10) {
        2, 3, 4, 7, 8 -> { 
            drawOval(hairColor,
                Offset(cx - headW * 0.54f, headTop - 4f),
                Size(headW * 1.08f, size.height * 0.40f))
        }
        9 -> { 
            drawCircle(hairColor,
                size.width * 0.28f,
                Offset(cx, headTop + size.height * 0.12f))
        }
    }
}

private fun DrawScope.drawAvatarHairFront(config: AvatarConfig) {
    val hairColor = HAIR_COLOURS.getOrElse(config.hairColor) { HAIR_COLOURS[0] }
    val cx = size.width / 2f
    val headTop = size.height * 0.09f
    val headW   = size.width  * 0.38f

    when (config.hairStyle % 10) {
        0 -> { 
            drawOval(hairColor,
                Offset(cx - headW * 0.52f, headTop - 4f),
                Size(headW * 1.04f, size.height * 0.14f))
        }
        1 -> { 
            val fringePath = Path().apply {
                moveTo(cx - headW * 0.52f, headTop + 4f)
                quadraticBezierTo(cx, headTop - 10f,
                    cx + headW * 0.52f, headTop + 4f)
                close()
            }
            drawPath(fringePath, hairColor)
        }
        5 -> { 
            drawOval(hairColor,
                Offset(cx - headW * 0.50f, headTop - 4f),
                Size(headW * 1.0f, size.height * 0.16f))
            drawRoundRect(hairColor.copy(0.8f),
                Offset(cx + headW * 0.38f, headTop + size.height * 0.04f),
                Size(10f, 28f), CornerRadius(5f))
        }
        6 -> { 
            drawOval(hairColor,
                Offset(cx - headW * 0.50f, headTop - 4f),
                Size(headW * 1.0f, size.height * 0.14f))
            drawCircle(hairColor,
                14f, Offset(cx, headTop - 8f))
        }
        10 -> { 
            val mohawkPath = Path().apply {
                moveTo(cx - 10f, headTop + 8f)
                lineTo(cx - 6f, headTop - 20f)
                lineTo(cx + 6f, headTop - 20f)
                lineTo(cx + 10f, headTop + 8f)
                close()
            }
            drawPath(mohawkPath, hairColor)
        }
    }
}

private fun DrawScope.drawAvatarAccessories(config: AvatarConfig) {
    val cx = size.width / 2f

    if (config.glasses >= 0) {
        val eyeY  = size.height * 0.24f
        val glassColor = Color.Black.copy(0.7f)
        drawOval(glassColor,
            Offset(cx - 22f, eyeY - 7f),
            Size(18f, 14f),
            style = Stroke(1.5f))
        drawOval(glassColor,
            Offset(cx + 4f, eyeY - 7f),
            Size(18f, 14f),
            style = Stroke(1.5f))
        drawLine(glassColor,
            Offset(cx - 4f, eyeY),
            Offset(cx + 4f, eyeY), 1.5f)
    }
}
