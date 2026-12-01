package com.kivi.kivigalaxyapp.ui.profile.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.StarGray

@Composable
fun MoodStar(emoji: String, color: Color, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "mood")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.8f, targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse), label = "mood_pulse"
    )

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp * pulse)
                .drawBehind {
                    drawCircle(color.copy(0.2f * pulse), radius = size.minDimension * 0.7f)
                    drawCircle(color.copy(0.5f), radius = size.minDimension * 0.35f)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 20.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text("Mood", style = MaterialTheme.typography.labelSmall,
            color = StarGray, fontSize = 9.sp)
    }
}
