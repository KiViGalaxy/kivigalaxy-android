package com.kivi.kivigalaxyapp.ui.explore.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun FloatingGalaxyCard(
    galaxy: PublicGalaxy,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "press"
    )

    Box(
        modifier = modifier
            .size(120.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onTap
            )
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .drawBehind {
                    drawCircle(color = Color(0xFF080820))
                    for (i in 1..4) {
                        drawOval(
                            color = NebulaPurple.copy(alpha = 0.15f / i),
                            topLeft = Offset(
                                size.width * 0.1f * i,
                                size.height * 0.3f
                            ),
                            size = Size(
                                size.width * (1f - 0.2f * i),
                                size.height * 0.4f
                            ),
                            style = Stroke(width = (4 - i).toFloat().dp.toPx())
                        )
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.6f),
                                CyberCyan.copy(alpha = 0.3f),
                                Color.Transparent
                            ),
                            radius = size.minDimension * 0.2f
                        ),
                        radius = size.minDimension * 0.2f
                    )
                }
        ) {
            if (galaxy.galaxyImageUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(galaxy.galaxyImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "${galaxy.galaxyName} galaxy",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color(0xFF050714).copy(alpha = 0.6f),
                                    Color(0xFF050714)
                                ),
                                radius = size.minDimension / 2f
                            )
                        )
                    }
            )
        }

        Box(
            modifier = Modifier
                .size(32.dp)
                .align(Alignment.BottomEnd)
                .offset(x = (-8).dp, y = (-8).dp)
                .clip(CircleShape)
                .border(2.dp, CyberCyan.copy(alpha = 0.7f), CircleShape)
                .background(Color(0xFF0A0E2A))
        ) {
            if (galaxy.avatarUrl != null) {
                AsyncImage(
                    model = galaxy.avatarUrl,
                    contentDescription = galaxy.ownerName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = galaxy.ownerName.take(2).uppercase(),
                        style = KiviTypography.labelSmall,
                        color = CyberCyan,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 20.dp)
                .drawBehind {
                    drawRoundRect(
                        color = Color(0xBB050714),
                        cornerRadius = CornerRadius(10.dp.toPx())
                    )
                }
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = galaxy.ownerName,
                style = KiviTypography.labelSmall,
                color = StarWhiteSoft,
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}
