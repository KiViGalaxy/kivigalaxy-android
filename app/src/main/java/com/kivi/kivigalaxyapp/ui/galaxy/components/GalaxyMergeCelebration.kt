package com.kivi.kivigalaxyapp.ui.galaxy.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple
import com.kivi.kivigalaxyapp.ui.theme.StarWhiteSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GalaxyMergeCelebration(
    myName: String,
    theirName: String,
    onDismiss: () -> Unit
) {
    val orb1X = remember { Animatable(-0.6f) }
    val orb2X = remember { Animatable(1.6f) }
    val mergeScale = remember { Animatable(0f) }
    val burst = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Fly in
        launch { orb1X.animateTo(.38f, tween(1000, easing = FastOutSlowInEasing)) }
        launch { orb2X.animateTo(.62f, tween(1000, easing = FastOutSlowInEasing)) }
        delay(900)
        // Burst
        launch { mergeScale.animateTo(1f, spring(Spring.DampingRatioLowBouncy)) }
        launch { burst.animateTo(1f, tween(500)) }
        launch { textAlpha.animateTo(1f, tween(600)) }
        delay(3500)
        onDismiss()
    }

    val t = rememberInfiniteTransition(label = "merge")
    val ringPulse by t.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "rp"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE000000))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Particle burst
            if (burst.value > 0f) {
                repeat(32) { i ->
                    val a = Math.toRadians((i * 11.25).toDouble())
                    val d = size.minDimension * 0.28f * burst.value
                    val cx2 = size.width / 2f + d * cos(a).toFloat()
                    val cy2 = size.height / 2f + d * sin(a).toFloat()
                    val particleColor = if (i % 2 == 0) CyberCyan else NebulaPurple
                    drawCircle(
                        color = particleColor.copy(burst.value * 0.85f),
                        radius = 4.dp.toPx(),
                        center = Offset(cx2, cy2)
                    )
                }
            }

            // Merge rings
            if (mergeScale.value > 0f) {
                for (r in 1..3) {
                    drawCircle(
                        color = CyberCyan.copy((0.15f - r * 0.04f) * mergeScale.value),
                        radius = size.minDimension * (0.18f + r * 0.07f) * ringPulse * mergeScale.value,
                        style = Stroke(1.5.dp.toPx())
                    )
                }
            }
        }

        // Flying orbs
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val w = maxWidth.value
            val h = maxHeight.value

            // Orb 1 (my galaxy)
            Box(
                Modifier
                    .size(80.dp)
                    .offset(x = (orb1X.value * w - 40).dp, y = (h / 2 - 40).dp)
                    .drawBehind {
                        drawCircle(CyberCyan.copy(.15f), size.minDimension * .65f)
                        drawCircle(Color(0xFF0A1628))
                        drawCircle(CyberCyan.copy(.5f), style = Stroke(1.5.dp.toPx()))
                    }
            )

            // Orb 2 (their galaxy)
            Box(
                Modifier
                    .size(80.dp)
                    .offset(x = (orb2X.value * w - 40).dp, y = (h / 2 - 40).dp)
                    .drawBehind {
                        drawCircle(NebulaPurple.copy(.15f), size.minDimension * .65f)
                        drawCircle(Color(0xFF1A0A2E))
                        drawCircle(NebulaPurple.copy(.5f), style = Stroke(1.5.dp.toPx()))
                    }
            )
        }

        // Text
        Column(
            Modifier
                .graphicsLayer { alpha = textAlpha.value }
                .offset(y = 160.dp)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "\u2726  Shared Galaxy Formed  \u2726",
                style = MaterialTheme.typography.headlineMedium,
                color = CyberCyan,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "$myName & $theirName now share the same universe.\nYour galaxies have merged.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarWhiteSoft,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}
