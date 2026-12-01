package com.kivi.kivigalaxyapp.ui.nebula.hub.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun ActiveNowRail(
    users: List<PublicGalaxy>,
    onUserTap: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        items(users, key = { it.userId }) { user ->
            // In a real app, we'd check if the user has an active pulse
            // For demo, we'll assume some have pulses based on ID
            val hasPulse = user.userId.hashCode() % 2 == 0
            val isPulseSeen = user.userId.hashCode() % 3 == 0

            PremiumActiveItem(
                name = user.ownerName,
                avatarUrl = user.avatarUrl,
                hasPulse = hasPulse,
                isPulseSeen = isPulseSeen,
                onClick = { onUserTap(user.userId) }
            )
        }
    }
}

@Composable
fun PremiumActiveItem(
    name: String,
    avatarUrl: String?,
    hasPulse: Boolean,
    isPulseSeen: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(68.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            // Pulse Ring
            if (hasPulse) {
                val pulseBrush = if (isPulseSeen) {
                    Brush.sweepGradient(listOf(StarGray.copy(0.4f), StarGray.copy(0.4f)))
                } else {
                    // Premium futuristic gradient (Cyan to Green)
                    Brush.sweepGradient(listOf(Color(0xFF00E676), CyberCyan, Color(0xFF00E676)))
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawCircle(
                                brush = pulseBrush,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                )
            }

            // Avatar
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A1A3E))
            ) {
                if (avatarUrl != null) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(
                            name.take(1).uppercase(),
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            // Online Dot (always show for "Active Now" section)
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.BottomEnd)
                    .offset((-2).dp, (-2).dp)
                    .background(Color(0xFF00E676), CircleShape)
                    .border(2.dp, Color(0xFF050714), CircleShape)
            )
        }

        Text(
            text = name.split(" ").first(),
            fontSize = 11.sp,
            color = if (hasPulse && !isPulseSeen) StarWhite else StarGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            fontWeight = if (hasPulse && !isPulseSeen) FontWeight.Bold else FontWeight.Normal
        )
    }
}
