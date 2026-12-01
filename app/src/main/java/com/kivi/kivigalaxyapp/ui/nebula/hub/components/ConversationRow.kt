package com.kivi.kivigalaxyapp.ui.nebula.hub.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.nebula.components.TypingDotsInline
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Conversation
import com.kivi.kivigalaxyapp.ui.nebula.data.model.ConversationType
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType
import com.kivi.kivigalaxyapp.ui.nebula.util.toRelativeTime
import com.kivi.kivigalaxyapp.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationRow(
    conv          : Conversation,
    currentUserId : String,
    onClick       : () -> Unit,
    onSwipeLeft   : () -> Unit,
    onSwipeRight  : () -> Unit,
    onLongPress   : () -> Unit,
    onPulseClick  : (String) -> Unit = {}
) {
    val unread = conv.unreadCounts[currentUserId] ?: 0
    val otherIdx = if (conv.memberIds.firstOrNull() == currentUserId) 1 else 0
    val otherId = conv.memberIds.getOrNull(otherIdx) ?: ""
    val otherName = conv.memberNames.getOrNull(otherIdx) ?: ""
    val otherAvatar = conv.memberAvatarUrls.getOrNull(otherIdx)
    val isOnline = conv.onlineMembers.contains(otherId)

    // Swipe gesture state
    val offsetX = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    val swipeThreshold = 120f
    val actionIconAlpha by animateFloatAsState(
        (abs(offsetX.value) / swipeThreshold).coerceIn(0f, 1f),
        label = "swipe_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
    ) {
        // Swipe background
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .graphicsLayer { alpha = if (offsetX.value > 0) actionIconAlpha else 0f }
                    .drawBehind { drawCircle(CyberCyan.copy(0.15f)) },
                contentAlignment = Alignment.Center
            ) { Text("📌", fontSize = 18.sp) }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .graphicsLayer { alpha = if (offsetX.value < 0) actionIconAlpha else 0f }
                    .drawBehind { drawCircle(NebulaPurple.copy(0.15f)) },
                contentAlignment = Alignment.Center
            ) { Text("🌌", fontSize = 18.sp) }
        }

        // Row content
        Row(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = offsetX.value }
                .background(if (unread > 0) Color(0x1500E5FF) else Color.Transparent)
                .pointerInput(conv.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            coroutineScope.launch {
                                when {
                                    offsetX.value > swipeThreshold  -> { onSwipeRight(); offsetX.animateTo(0f) }
                                    offsetX.value < -swipeThreshold -> { onSwipeLeft();  offsetX.animateTo(0f) }
                                    else -> offsetX.animateTo(0f, spring())
                                }
                            }
                        }
                    ) { _, dragAmount ->
                        coroutineScope.launch {
                            offsetX.snapTo((offsetX.value + dragAmount).coerceIn(-180f, 180f))
                        }
                    }
                }
                .combinedClickable(
                    onClick    = onClick,
                    onLongClick= onLongPress
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // AVATAR with Premium Pulse Ring
            Box(
                modifier = Modifier.size(62.dp),
                contentAlignment = Alignment.Center
            ) {
                if (conv.hasPulse) {
                    val pulseBrush = if (conv.isPulseSeen) 
                        Brush.sweepGradient(listOf(StarGray.copy(0.4f), StarGray.copy(0.4f)))
                    else 
                        Brush.sweepGradient(listOf(Color(0xFF00E676), CyberCyan, Color(0xFF00E676)))

                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .drawBehind {
                                drawCircle(brush = pulseBrush, style = Stroke(2.2.dp.toPx()))
                            }
                            .clickable { onPulseClick(otherId) }
                    )
                }

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A1A3E))
                        .clickable { if (conv.hasPulse) onPulseClick(otherId) else onClick() }
                ) {
                    if (otherAvatar != null) {
                        AsyncImage(otherAvatar, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                            Text(otherName.take(1).uppercase(), color = NebulaPurple, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                    }
                }

                if (isOnline && !conv.hasPulse) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .align(Alignment.BottomEnd)
                            .background(Color(0xFF00E676), CircleShape)
                            .border(2.dp, Color(0xFF050714), CircleShape)
                    )
                }
            }

            // TEXT CONTENT
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (conv.type == ConversationType.GROUP) conv.groupName ?: "Group" else otherName,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unread > 0) StarWhite else StarWhiteSoft,
                    fontWeight = if (unread > 0) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val preview = when (conv.lastMessageType) {
                    MessageType.IMAGE -> "📸 Transmission"
                    MessageType.VIDEO -> "🎬 Visual Signal"
                    else -> if (conv.lastSenderId == currentUserId) "You: ${conv.lastMessage}" else conv.lastMessage
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (conv.typingMembers.any { it != currentUserId }) {
                        TypingDotsInline()
                    } else {
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (unread > 0) StarWhite else StarGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = " • ${conv.lastMessageTime.toRelativeTime()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarGray
                        )
                    }
                }
            }

            if (unread > 0) {
                Box(Modifier.size(8.dp).background(CyberCyan, CircleShape))
            }
        }
    }
}
