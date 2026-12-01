package com.kivi.kivigalaxyapp.ui.search.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.follow.components.FollowButton
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun SearchResultCard(galaxy: PublicGalaxy, onTap: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .drawBehind {
                drawRoundRect(Color(0x1AFFFFFF), cornerRadius = CornerRadius(16.dp.toPx()))
                drawRoundRect(Color(0x33FFFFFF), cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(0.5.dp.toPx()))
            }
            .clickable(onClick = onTap)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mini galaxy visual
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape)
                .background(Color(0xFF0D0D2E))
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Brush.radialGradient(
                    listOf(CyberCyan.copy(0.3f), NebulaPurple.copy(0.2f), Color.Transparent)
                ))
            }
            if (galaxy.avatarUrl != null) {
                AsyncImage(galaxy.avatarUrl, null, Modifier.size(28.dp)
                    .align(Alignment.Center).clip(CircleShape),
                    contentScale = ContentScale.Crop)
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(galaxy.galaxyName, style = MaterialTheme.typography.titleLarge,
                color = StarWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("by ${galaxy.ownerName}", style = MaterialTheme.typography.labelSmall,
                color = StarGray)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStat("${galaxy.energyPoints}pt", CyberCyan)
                MiniStat(galaxy.vibe, PurpleGlow)
            }
        }

        FollowButton(
            targetUserId = galaxy.userId,
            targetName = galaxy.ownerName,
            modifier = Modifier.padding(end = 4.dp)
        )

        Icon(Icons.Default.ChevronRight, null, tint = StarGray, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun MiniStat(text: String, color: Color) {
    Box(
        modifier = Modifier
            .drawBehind {
                drawRoundRect(color.copy(0.15f), cornerRadius = CornerRadius(8.dp.toPx()))
            }
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(text, fontSize = 10.sp, color = color, fontWeight = FontWeight.Medium)
    }
}
