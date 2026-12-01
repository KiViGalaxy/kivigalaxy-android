package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.nebula.util.formatDuration
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.StarGray

@Composable
fun VoiceBubble(
    message  : Message,
    isFromMe : Boolean,
    shape    : RoundedCornerShape
) {
    var isPlaying by remember { mutableStateOf(false) }
    var playProgress by remember { mutableStateOf(0f) }
    val infiniteTransition = rememberInfiniteTransition(label = "voice")

    val waveformAnimAlpha by infiniteTransition.animateFloat(
        0.4f, 1.0f,
        infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "wf_alpha"
    )

    Box(
        modifier = Modifier
            .widthIn(min = 180.dp, max = 260.dp)
            .clip(shape)
            .drawBehind {
                drawRoundRect(
                    if (isFromMe) Brush.linearGradient(
                        listOf(Color(0xFF4A1BB0), Color(0xFF2D0A7A)))
                    else Brush.linearGradient(
                        listOf(Color(0xFF141428), Color(0xFF0D0D20))),
                    cornerRadius = CornerRadius(18.dp.toPx())
                )
            }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Play/pause button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .drawBehind {
                        drawCircle(
                            if (isPlaying) CyberCyan.copy(0.2f) else Color(0x22FFFFFF)
                        )
                        drawCircle(
                            if (isPlaying) CyberCyan else Color(0x55FFFFFF),
                            style = Stroke(1.dp.toPx())
                        )
                    }
                    .clickable { isPlaying = !isPlaying },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isPlaying) "⏸" else "▶",
                    fontSize = 14.sp,
                    color = Color.White
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                // Waveform visualizer
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                ) {
                    val waveform = message.voiceWaveform.ifEmpty {
                        // Default waveform if not provided
                        (0 until 30).map { kotlin.math.sin(it * 0.4f) * 0.5f + 0.5f }
                    }

                    val barWidth  = (size.width / waveform.size) * 0.6f
                    val spacing   = size.width / waveform.size
                    val playedIdx = (playProgress * waveform.size).toInt()

                    waveform.forEachIndexed { i, amplitude ->
                        val barHeight = amplitude * size.height * 0.9f
                        val x = i * spacing + spacing / 2f
                        val played = i < playedIdx

                        val barColor = when {
                            played -> CyberCyan
                            isPlaying && i == playedIdx ->
                                CyberCyan.copy(waveformAnimAlpha)
                            else -> Color(0x55FFFFFF)
                        }

                        drawRoundRect(
                            barColor,
                            Offset(x - barWidth / 2f,
                                (size.height - barHeight) / 2f),
                            Size(barWidth, barHeight.coerceAtLeast(3.dp.toPx())),
                            CornerRadius(barWidth / 2f)
                        )
                    }
                }

                // Duration
                Text(
                    formatDuration(
                        if (isPlaying) (message.voiceDuration!! * playProgress).toLong()
                        else message.voiceDuration ?: 0L
                    ),
                    fontSize = 10.sp,
                    color    = StarGray.copy(0.7f)
                )
            }
        }
    }
}
