package com.kivi.kivigalaxyapp.ui.explore.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.follow.components.FollowButton
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun GalaxyDetailSheet(
    galaxy: PublicGalaxy,
    onVisit: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetOffset = remember { Animatable(400f) }
    val backdropAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            backdropAlpha.animateTo(1f, tween(250))
        }
        launch {
            sheetOffset.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
    }

    BackHandler { onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind { drawRect(Color(0x77000000).copy(alpha = backdropAlpha.value)) }
            .clickable { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer { translationY = sheetOffset.value }
                .fillMaxWidth()
                .drawBehind {
                    drawRoundRect(
                        color = Color(0xF0050714),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0x33FFFFFF),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                .clickable(enabled = false) {}
                .padding(top = 16.dp, bottom = 48.dp, start = 24.dp, end = 24.dp)
        ) {
            Box(
                Modifier
                    .width(36.dp).height(4.dp)
                    .background(Color(0x55FFFFFF), RoundedCornerShape(2.dp))
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0D0D2E))
                ) {
                    if (galaxy.galaxyImageUrl != null) {
                        AsyncImage(
                            model = galaxy.galaxyImageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Canvas(Modifier.fillMaxSize()) {
                            drawCircle(Brush.radialGradient(
                                listOf(CyberCyan.copy(0.4f), NebulaPurple.copy(0.3f), Color.Transparent)
                            ))
                        }
                    }
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = galaxy.galaxyName,
                            style = KiviTypography.headlineMedium,
                            color = Color.White
                        )
                        FollowButton(
                            targetUserId = galaxy.userId,
                            targetName = galaxy.ownerName
                        )
                    }
                    Text(
                        text = "by ${galaxy.ownerName}",
                        style = KiviTypography.bodyMedium,
                        color = StarGray
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .drawBehind {
                                drawRoundRect(
                                    color = NebulaPurple.copy(0.3f),
                                    cornerRadius = CornerRadius(12.dp.toPx())
                                )
                                drawRoundRect(
                                    color = NebulaPurple.copy(0.5f),
                                    cornerRadius = CornerRadius(12.dp.toPx()),
                                    style = Stroke(1.dp.toPx())
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = galaxy.vibe,
                            style = KiviTypography.labelSmall,
                            color = PurpleGlow
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatPill(label = "Energy", value = "${galaxy.energyPoints}pt")
                StatPill(label = "Elements", value = "${galaxy.elementCount}")
                StatPill(label = "Visitors", value = "${galaxy.visitorCount}")
            }

            Spacer(Modifier.height(28.dp))

            GlowButton(
                text = "Enter Their Galaxy",
                onClick = onVisit,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun StatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = KiviTypography.headlineMedium.copy(fontSize = 20.sp),
            color = CyberCyan
        )
        Text(
            text = label,
            style = KiviTypography.labelSmall,
            color = StarGray
        )
    }
}
