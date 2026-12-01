package com.kivi.kivigalaxyapp.ui.profile.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import com.kivi.kivigalaxyapp.data.model.UserProfile
import com.kivi.kivigalaxyapp.ui.avatar.AvatarCanvas
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun ProfileOrb(
    profile: UserProfile,
    avatarConfig: AvatarConfig?,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "profile_orb")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse), label = "glow"
    )

    Box(modifier = modifier.clickable { onEdit() }, contentAlignment = Alignment.Center) {
        repeat(3) { i ->
            Box(modifier = Modifier
                .size((110 + i * 16).dp * glowPulse)
                .drawBehind {
                    drawCircle(CyberCyan.copy(alpha = (0.12f - i * 0.03f)))
                }
            )
        }

        Box(
            modifier = Modifier
                .size(110.dp)
                .drawBehind {
                    drawCircle(Color(0xFF0A1628))
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(CyberCyan.copy(0.35f), Color.Transparent),
                            center = Offset(size.width * 0.35f, size.height * 0.3f),
                            radius = size.minDimension * 0.6f
                        )
                    )
                    drawCircle(Color.White.copy(0.1f),
                        radius = size.minDimension * 0.22f,
                        center = Offset(size.width * 0.35f, size.height * 0.3f))
                    drawCircle(CyberCyan.copy(0.4f), style = Stroke(1.5.dp.toPx()))
                },
            contentAlignment = Alignment.Center
        ) {
            when {
                profile.avatarConfigId!!.isNotEmpty() && avatarConfig != null -> {
                    AvatarCanvas(config = avatarConfig, modifier = Modifier.fillMaxSize(0.75f))
                }
                profile.photoUrl != null -> {
                    AsyncImage(
                        model = profile.photoUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(0.85f).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
                else -> {
                    Text(
                        profile.displayName.take(2).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CyberCyan,
                        fontFamily = OrbitronFamily
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(28.dp)
                .align(Alignment.BottomEnd)
                .offset(x = (-4).dp, y = (-4).dp)
                .clip(CircleShape)
                .background(NebulaPurple)
                .border(1.5.dp, CyberCyan.copy(0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Edit, null, tint = StarWhite, modifier = Modifier.size(14.dp))
        }
    }
}
