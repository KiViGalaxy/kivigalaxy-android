package com.kivi.kivigalaxyapp.ui.nebula.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan

@Composable
fun TypingDotsInline(
    modifier: Modifier = Modifier,
    dotColor: Color = CyberCyan
) {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")
    
    Row(
        modifier = modifier.height(12.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val delay = index * 200
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = 600
                        0.2f at delay
                        1f at delay + 200
                        0.2f at delay + 400
                    },
                    repeatMode = RepeatMode.Restart
                ),
                label = "dot_alpha_$index"
            )
            
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .background(dotColor.copy(alpha = alpha), CircleShape)
            )
        }
    }
}
