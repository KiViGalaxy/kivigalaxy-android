package com.kivi.kivigalaxyapp.ui.galaxy.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.avatar.components.AvatarRenderer
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun GalaxyTopBar(
    galaxyName: String,
    ownerName: String,
    energyProgress: Float,
    ownerAvatarUrl: String?,
    useAvatar: Boolean = false,
    avatarConfigId: String? = null,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // User Profile & Names
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.clickable { onProfileClick() }
        ) {
            // Profile Image (Premium Identity)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(StarWhite.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    useAvatar && avatarConfigId != null -> {
                        AvatarRenderer(
                            configId = avatarConfigId,
                            modifier = Modifier.fillMaxSize(0.85f)
                        )
                    }
                    ownerAvatarUrl != null -> {
                        AsyncImage(
                            model = ownerAvatarUrl,
                            contentDescription = "Profile",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    else -> {
                        // Professional Gradient Placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(KiviGradients.Cyber),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ownerName.take(1).uppercase(),
                                color = DeepSpace,
                                style = KiviTypography.titleLarge,
                                fontSize = 20.sp
                            )
                        }
                    }
                }
            }

            Column {
                Text(
                    text = ownerName,
                    style = KiviTypography.titleMedium,
                    color = StarWhite
                )
                Text(
                    text = galaxyName,
                    style = KiviTypography.labelSmall,
                    color = CyberCyan.copy(alpha = 0.7f)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Energy progress ring
            EnergyRing(
                progress = energyProgress,
                modifier = Modifier.size(48.dp)
            )

            // Logout Button
            IconButton(
                onClick = onLogout,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(StarWhite.copy(alpha = 0.05f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Logout",
                    tint = StarWhite.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun EnergyRing(progress: Float, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000),
        label = "energy"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 3.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2f

            // Background track
            drawCircle(
                color = StarWhite.copy(alpha = 0.2f),
                radius = radius,
                style = Stroke(width = strokeWidth)
            )

            // Progress arc
            drawArc(
                color = CyberCyan,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )
        }

        // Percentage text inside
        Text(
            text = "${(progress * 100).toInt()}%",
            style = KiviTypography.labelSmall,
            color = StarWhite,
            fontSize = 10.sp
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF050714)
@Composable
fun GalaxyTopBarPreview() {
    GalaxyTopBar(
        galaxyName = "Kishan Galaxy",
        ownerName = "Kishan",
        energyProgress = 0.64f,
        ownerAvatarUrl = null,
        onProfileClick = {},
        onLogout = {}
    )
}
