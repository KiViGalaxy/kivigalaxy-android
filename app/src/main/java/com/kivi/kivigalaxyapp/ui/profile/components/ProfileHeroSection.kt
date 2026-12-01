package com.kivi.kivigalaxyapp.ui.profile.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.UserProfile
import com.kivi.kivigalaxyapp.ui.avatar.components.AvatarRenderer
import com.kivi.kivigalaxyapp.ui.theme.*
import com.kivi.kivigalaxyapp.util.formatCount

@Composable
fun ProfileHeroSection(
    profile        : UserProfile,
    parallaxOffset : Float,
    onEditProfile  : () -> Unit,
    onSettings     : () -> Unit,
    onAvatarTap    : () -> Unit,
    onFollowers    : () -> Unit,
    onFollowing    : () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hero")
    val ringRotation by infiniteTransition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(15000, easing = LinearEasing)), label = "ring"
    )

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // ── PREMIUM BANNER (TWITTER STYLE) ───────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .graphicsLayer { translationY = parallaxOffset * 0.5f }
        ) {
            if (profile.bannerUrl != null) {
                AsyncImage(
                    model = profile.bannerUrl,
                    contentDescription = "Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(DeepSpace, Color(0xFF0D1B3E))))
                )
            }
            
            // Bottom gradient for text readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.6f))))
            )
            
            // HUD Overlays on Banner
            HUDBracketsSmall(Modifier.fillMaxSize().padding(16.dp))
        }

        // ── PROFILE AVATAR & ACTIONS ─────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Overlapping Avatar Orb
            Box(
                modifier = Modifier
                    .offset(y = (-50).dp)
                    .size(100.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer HUD Ring
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = CyberCyan.copy(0.5f),
                        startAngle = ringRotation,
                        sweepAngle = 280f,
                        useCenter = false,
                        style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                    )
                }

                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(DeepSpace)
                        .border(3.dp, DeepSpace, CircleShape) // "Twitter gap"
                        .border(1.dp, CyberCyan, CircleShape)
                        .clickable { onAvatarTap() },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        profile.photoUrl != null -> {
                            AsyncImage(
                                model = profile.photoUrl,
                                contentDescription = "Profile Photo",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        profile.useAvatar && profile.avatarConfigId != null -> {
                            AvatarRenderer(
                                configId = profile.avatarConfigId,
                                modifier = Modifier.fillMaxSize(0.8f)
                            )
                        }
                        else -> {
                            Text(
                                profile.displayName.take(1).uppercase(),
                                fontFamily = OrbitronFamily,
                                color = CyberCyan,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Edit Profile Button (Top Right of content)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onSettings,
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(0.05f), CircleShape)
                        .border(0.5.dp, Color.White.copy(0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.Settings, null, tint = StarWhite, modifier = Modifier.size(18.dp))
                }

                Button(
                    onClick = onEditProfile,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .border(1.dp, Color.White.copy(0.3f), RoundedCornerShape(17.dp))
                ) {
                    Text("Edit Galaxy", color = StarWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ── USER INFO ────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-40).dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    profile.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = StarWhite,
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold
                )
                if (profile.isVerified) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.Verified, null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                }
            }
            
            Text(
                "@${profile.username}",
                style = MaterialTheme.typography.bodyMedium,
                color = StarGray
            )

            if (profile.galaxyName.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "CORE: ${profile.galaxyName.uppercase()}",
                    fontSize = 10.sp,
                    fontFamily = OrbitronFamily,
                    color = CyberCyan.copy(0.7f),
                    letterSpacing = 1.sp
                )
            }

            if (profile.bio.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    profile.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarWhiteSoft,
                    lineHeight = 20.sp
                )
            }

            // Location & Link
            if (profile.location.isNotEmpty() || profile.website.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (profile.location.isNotEmpty()) {
                        Text("📍 ${profile.location}", fontSize = 12.sp, color = StarGray)
                    }
                    if (profile.website.isNotEmpty()) {
                        Text("🔗 ${profile.website}", fontSize = 12.sp, color = CyberCyan)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Stats Orbiting/In Orbit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(modifier = Modifier.clickable { onFollowing() }) {
                    Text(formatCount(profile.followingCount), color = StarWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    Text("Orbiting", color = StarGray, fontSize = 14.sp)
                }
                Row(modifier = Modifier.clickable { onFollowers() }) {
                    Text(formatCount(profile.followerCount), color = StarWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    Text("In Orbit", color = StarGray, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun HUDBracketsSmall(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val len = 12.dp.toPx()
        val thickness = 1.dp.toPx()
        val color = CyberCyan.copy(0.3f)
        
        // Top Left
        drawLine(color, Offset(0f, 0f), Offset(len, 0f), thickness)
        drawLine(color, Offset(0f, 0f), Offset(0f, len), thickness)
        
        // Bottom Right
        drawLine(color, Offset(size.width, size.height), Offset(size.width - len, size.height), thickness)
        drawLine(color, Offset(size.width, size.height), Offset(size.width, size.height - len), thickness)
    }
}
