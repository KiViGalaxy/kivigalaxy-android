package com.kivi.kivigalaxyapp.ui.signals.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.*
import com.kivi.kivigalaxyapp.ui.follow.components.FollowButton
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun SignalItem(
    signal: Signal,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgAlpha = if (signal.isRead) 0.0f else 0.08f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .drawBehind {
                drawRoundRect(
                    color = CyberCyan.copy(alpha = bgAlpha),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0x22FFFFFF),
                    cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(0.5.dp.toPx())
                )
            }
            .clickable(onClick = onTap)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.size(44.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A1A3E))
                    .align(Alignment.TopStart)
            ) {
                if (signal.fromAvatarUrl != null) {
                    AsyncImage(
                        model = signal.fromAvatarUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = signal.fromUserName.take(1).uppercase(),
                            color = CyberCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(signal.type.badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(text = signal.type.icon, fontSize = 10.sp)
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = signal.type.buildMessage(signal),
                style = MaterialTheme.typography.bodyMedium,
                color = StarWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = signal.timestamp.toRelativeTime(),
                style = MaterialTheme.typography.labelSmall,
                color = StarGray
            )
        }

        if (signal.fromUserId.isNotEmpty() && signal.fromUserId != "SYSTEM") {
            FollowButton(
                targetUserId = signal.fromUserId,
                targetName = signal.fromUserName,
                modifier = Modifier.scale(0.8f)
            )
        }

        if (!signal.isRead) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(CyberCyan, CircleShape)
            )
        }
    }
}

private fun Modifier.scale(scale: Float): Modifier = this.graphicsLayer {
    scaleX = scale
    scaleY = scale
}

fun Long.toRelativeTime(): String {
    val diff = System.currentTimeMillis() - this
    return when {
        diff < 60_000 -> "just now"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        else -> "${diff / 86_400_000}d ago"
    }
}
