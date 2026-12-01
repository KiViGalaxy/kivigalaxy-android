package com.kivi.kivigalaxyapp.ui.nebula.media

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.nebula.util.formatDuration
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhite
import kotlinx.coroutines.delay

@Composable
fun VoiceRecorderOverlay(
    onCancel: () -> Unit,
    onSend  : (Long, List<Float>) -> Unit
) {
    val startTime = remember { System.currentTimeMillis() }
    var elapsed by remember { mutableLongStateOf(0L) }
    val waveform = remember { mutableStateListOf<Float>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(100)
            elapsed = System.currentTimeMillis() - startTime
            // Simulate waveform amplitude
            val amplitude = (Math.random().toFloat() * 0.6f + 0.2f)
            if (waveform.size < 60) {
                waveform.add(amplitude)
            } else {
                waveform.removeAt(0)
                waveform.add(amplitude)
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "rec")
    val dotPulse by infiniteTransition.animateFloat(
        0.4f, 1.0f,
        infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "dot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDD050714))
            .clickable(enabled = false) {}
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .drawBehind {
                    drawRoundRect(Color(0xF5060818),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()))
                    drawRoundRect(Color(0xFF1A0A2E).copy(0.8f),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
                        style = Stroke(1.dp.toPx()))
                }
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Recording header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .graphicsLayer { alpha = dotPulse }
                        .background(Color(0xFFFF5252), CircleShape)
                )
                Text(
                    "● Recording Pulsar Signal",
                    style  = MaterialTheme.typography.titleLarge,
                    color  = StarWhite
                )
            }

            Text(
                formatDuration(elapsed),
                fontFamily = OrbitronFamily,
                fontSize   = 36.sp,
                color      = CyberCyan,
                fontWeight = FontWeight.Bold
            )

            // Live waveform
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                if (waveform.isNotEmpty()) {
                    val barWidth = size.width / waveform.size * 0.6f
                    val spacing  = size.width / waveform.size

                    waveform.forEachIndexed { i, amp ->
                        val barHeight = amp * size.height * 0.85f
                        val x = i * spacing + spacing / 2f
                        val isRecent = i > waveform.size - 10

                        drawRoundRect(
                            if (isRecent) CyberCyan else CyberCyan.copy(0.4f),
                            Offset(x - barWidth / 2f, (size.height - barHeight) / 2f),
                            Size(barWidth, barHeight.coerceAtLeast(4.dp.toPx())),
                            CornerRadius(barWidth / 2f)
                        )
                    }
                }
            }

            Text(
                "Slide left to cancel · Release to send",
                style = MaterialTheme.typography.labelSmall,
                color = StarGray
            )

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Cancel
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .drawBehind {
                            drawCircle(Color(0xFFFF5252).copy(0.15f))
                            drawCircle(Color(0xFFFF5252).copy(0.4f),
                                style = Stroke(1.dp.toPx()))
                        }
                        .clickable { onCancel() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("🗑", fontSize = 24.sp)
                }

                // Send
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .drawBehind {
                            drawCircle(
                                Brush.radialGradient(
                                    listOf(CyberCyan, Color(0xFF0080AA))
                                )
                            )
                        }
                        .clickable {
                            onSend(elapsed, waveform.toList())
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("📡", fontSize = 24.sp)
                }
            }
        }
    }
}
