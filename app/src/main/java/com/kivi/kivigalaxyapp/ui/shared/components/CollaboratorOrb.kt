package com.kivi.kivigalaxyapp.ui.shared.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.theme.CosmicMagenta
import com.kivi.kivigalaxyapp.ui.theme.StarGray

@Composable
fun CollaboratorOrb(
    avatarUrl: String?,
    name: String,
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "collab")
    val onlineGlow by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "online_glow"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(52.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.Center)
                    .drawBehind {
                        if (isOnline) {
                            drawCircle(CosmicMagenta.copy(onlineGlow * 0.25f),
                                radius = size.minDimension * 0.65f)
                        }
                        drawCircle(Color(0xFF1A0A2E))
                        drawCircle(
                            CosmicMagenta.copy(if (isOnline) 0.6f else 0.2f),
                            style = Stroke(1.5.dp.toPx())
                        )
                    }
                    .clip(CircleShape)
            ) {
                if (avatarUrl != null) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            if (isOnline) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .align(Alignment.BottomEnd)
                        .background(Color(0xFF00E676), CircleShape)
                        .border(2.dp, Color(0xFF050714), CircleShape)
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = name,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = StarGray,
            fontSize = 9.sp
        )
    }
}
