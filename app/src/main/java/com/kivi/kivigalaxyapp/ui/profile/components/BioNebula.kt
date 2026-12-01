package com.kivi.kivigalaxyapp.ui.profile.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple
import com.kivi.kivigalaxyapp.ui.theme.StarWhiteSoft

@Composable
fun BioNebula(bio: String, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "bio_nebula")
    val wispAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Reverse),
        label = "wisp"
    )

    Box(
        modifier = modifier
            .drawBehind {
                for (i in 0..4) {
                    drawCircle(
                        color = NebulaPurple.copy(alpha = 0.04f * wispAlpha),
                        radius = size.minDimension * (0.5f + i * 0.2f),
                        center = Offset(
                            size.width * (0.3f + i * 0.1f),
                            size.height * (0.4f + i * 0.08f)
                        )
                    )
                }
                drawRoundRect(
                    Color(0x33FFFFFF),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
                drawRoundRect(
                    Color(0x22FFFFFF),
                    cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(0.5.dp.toPx())
                )
            }
            .padding(12.dp)
    ) {
        Text(
            text = bio,
            style = MaterialTheme.typography.bodyMedium,
            color = StarWhiteSoft,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}
