package com.kivi.kivigalaxyapp.ui.signals.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan

@Composable
fun SignalBadge(count: Int, modifier: Modifier = Modifier) {
    if (count <= 0) return

    val infiniteTransition = rememberInfiniteTransition(label = "signal_pulse")
    
    // Scale pulse for the background ring
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )

    // Alpha pulse for the background ring
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier.size(18.dp),
        contentAlignment = Alignment.Center
    ) {
        // The pulsing "aura"
        Box(
            modifier = Modifier
                .fillMaxSize()
                .scale(scale)
                .background(CyberCyan.copy(alpha = alpha), CircleShape)
        )

        // The solid badge
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(CyberCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (count > 9) "9+" else count.toString(),
                fontSize = 8.sp,
                color = Color(0xFF050714),
                fontWeight = FontWeight.Bold,
                lineHeight = 8.sp
            )
        }
    }
}
