package com.kivi.kivigalaxyapp.ui.profile.edit.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.UserProfile
import com.kivi.kivigalaxyapp.ui.avatar.components.AvatarRenderer
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun AvatarEditSection(
    profile      : UserProfile,
    isUploading  : Boolean,
    onPhotoTap   : () -> Unit,
    onAvatarBuild: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Current avatar with edit overlay
        Box(
            modifier = Modifier.size(90.dp),
            contentAlignment = Alignment.Center
        ) {
            // Orb with photo/avatar inside
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .drawBehind {
                        repeat(3) { i ->
                            drawCircle(CyberCyan.copy((.12f - i*.03f).coerceAtLeast(0f)),
                                size.minDimension * (.55f + i*.14f))
                        }
                        drawCircle(Color(0xFF060D20))
                        drawCircle(CyberCyan.copy(0.4f), style = Stroke(1.5.dp.toPx()))
                    }
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isUploading) {
                    CircularProgressIndicator(color = CyberCyan,
                        modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                } else when {
                    profile.useAvatar && profile.avatarConfigId != null ->
                        AvatarRenderer(configId = profile.avatarConfigId,
                            modifier = Modifier.fillMaxSize(0.78f))
                    profile.photoUrl != null ->
                        AsyncImage(model = profile.photoUrl, contentDescription = null,
                            modifier = Modifier.fillMaxSize(0.88f).clip(CircleShape),
                            contentScale = ContentScale.Crop)
                    else ->
                        Text(profile.displayName.take(2).uppercase(),
                            fontFamily = OrbitronFamily,
                            color = CyberCyan, fontSize = 24.sp,
                            fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Two action buttons
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Upload photo
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .drawBehind {
                        drawRoundRect(Color(0x22FFFFFF),
                            cornerRadius = CornerRadius(20.dp.toPx()))
                        drawRoundRect(CyberCyan.copy(0.3f),
                            cornerRadius = CornerRadius(20.dp.toPx()),
                            style = Stroke(1.dp.toPx()))
                    }
                    .clickable(onClick = onPhotoTap)
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("📸", fontSize = 14.sp)
                    Text("Upload Photo", fontSize = 13.sp, color = CyberCyan)
                }
            }

            // Build avatar
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .drawBehind {
                        drawRoundRect(NebulaPurple.copy(0.2f),
                            cornerRadius = CornerRadius(20.dp.toPx()))
                        drawRoundRect(NebulaPurple.copy(0.6f),
                            cornerRadius = CornerRadius(20.dp.toPx()),
                            style = Stroke(1.dp.toPx()))
                    }
                    .clickable(onClick = onAvatarBuild)
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🪐", fontSize = 14.sp)
                    Text("Build Avatar", fontSize = 13.sp, color = PurpleGlow)
                }
            }
        }
    }
}
