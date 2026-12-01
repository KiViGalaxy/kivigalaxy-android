package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.nebula.components.TypingDotsInline
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Conversation
import com.kivi.kivigalaxyapp.ui.nebula.data.model.ConversationType
import com.kivi.kivigalaxyapp.ui.nebula.util.toRelativeTime
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhite
import com.kivi.kivigalaxyapp.ui.theme.StarWhiteSoft

@Composable
fun ChannelHeader(
    conversation  : Conversation?,
    currentUserId : String,
    onBack        : () -> Unit,
    onViewProfile : (String) -> Unit,
    onNovaBurst   : () -> Unit,
    onMute        : () -> Unit,
    onBlock       : () -> Unit
) {
    if (conversation == null) return

    val otherIdx    = if (conversation.memberIds.firstOrNull() == currentUserId) 1 else 0
    val otherName   = conversation.memberNames.getOrNull(otherIdx) ?: ""
    val otherAvatar = conversation.memberAvatarUrls.getOrNull(otherIdx)
    val otherColor  = conversation.memberColors.getOrNull(otherIdx) ?: 0xFF7B2FFF
    val isOnline    = conversation.onlineMembers.contains(
        conversation.memberIds.getOrNull(otherIdx))
    val typingOthers = conversation.typingMembers.filter { it != currentUserId }
    var showMenu by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "header")
    val onlinePulse by infiniteTransition.animateFloat(
        0.6f, 1.0f,
        infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "online_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xEE050714), Color(0xAA050714), Color.Transparent)
                    )
                )
            }
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = StarWhite)
            }

            // Tappable avatar → profile
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clickable {
                        conversation.memberIds.getOrNull(otherIdx)?.let {
                            onViewProfile(it) }
                    }
                    .drawBehind {
                        if (isOnline) {
                            drawCircle(
                                Color(0xFF00E676).copy(0.25f * onlinePulse),
                                size.minDimension * 0.60f
                            )
                        }
                        drawCircle(
                            Brush.radialGradient(
                                listOf(
                                    Color(otherColor).copy(0.8f),
                                    Color(otherColor).copy(0.3f),
                                    Color(0xFF050714)
                                ),
                                Offset(size.width*.35f, size.height*.30f),
                                size.minDimension*.75f
                            )
                        )
                        drawCircle(
                            Color(otherColor).copy(if (isOnline) 0.6f else 0.3f),
                            style = Stroke(1.5.dp.toPx())
                        )
                    }
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (otherAvatar != null) {
                    AsyncImage(otherAvatar, null,
                        Modifier.fillMaxSize(.82f).clip(CircleShape),
                        contentScale = ContentScale.Crop)
                } else {
                    Text(otherName.take(1).uppercase(),
                        color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (conversation.type == ConversationType.GROUP)
                        conversation.groupName ?: "Galaxy Cluster"
                    else otherName,
                    style = MaterialTheme.typography.titleLarge,
                    color = StarWhite, fontWeight = FontWeight.SemiBold
                )
                // Status line: typing OR online/seen
                when {
                    typingOthers.isNotEmpty() -> {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TypingDotsInline()
                            Text("transmitting...",
                                fontSize = 11.sp, color = CyberCyan)
                        }
                    }
                    isOnline -> Text("● Transmission Active",
                        fontSize = 11.sp, color = Color(0xFF00E676))
                    else -> Text("Last orbit: ${conversation.lastMessageTime.toRelativeTime()}",
                        fontSize = 11.sp, color = StarGray)
                }
            }

            // Info actions
            Row {
                IconButton(onClick = { /* voice call */ }) {
                    Text("📞", fontSize = 18.sp)
                }
                IconButton(onClick = { /* video call */ }) {
                    Text("📹", fontSize = 18.sp)
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, null, tint = StarWhite)
                    }
                    DropdownMenu(
                        expanded        = showMenu,
                        onDismissRequest= { showMenu = false },
                        modifier = Modifier.background(Color(0xFF0D1035))
                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("💥"); Text("Nova Burst Mode", color = StarWhiteSoft)
                                }
                            },
                            onClick = { onNovaBurst(); showMenu = false }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("🔕"); Text("Silence Field", color = StarWhiteSoft)
                                }
                            },
                            onClick = { onMute(); showMenu = false }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("🚫"); Text("Block Signal", color = StarWhiteSoft)
                                }
                            },
                            onClick = { onBlock(); showMenu = false }
                        )
                    }
                }
            }
        }
    }
}
