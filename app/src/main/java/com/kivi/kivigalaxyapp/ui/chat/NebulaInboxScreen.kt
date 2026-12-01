package com.kivi.kivigalaxyapp.ui.chat

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.NebulaChatRoom
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun NebulaInboxScreen(
    viewModel: NebulaInboxViewModel = hiltViewModel(),
    onOpenChat: (String) -> Unit,    // chatRoomId
    onViewPulse: (String) -> Unit,   // userId
    onBack    : () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var isSearchVisible by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        HyperSpaceBackground(intensity = 0.5f)

        Column(Modifier.fillMaxSize()) {
            // Premium Fixed Header
            Surface(
                color = Color(0xCC050714),
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, null, tint = StarWhite)
                        }
                        
                        Text(
                            "Nebula",
                            style = MaterialTheme.typography.headlineSmall,
                            color = StarWhite,
                            fontFamily = OrbitronFamily,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = { isSearchVisible = !isSearchVisible }) {
                            Icon(
                                if (isSearchVisible) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = null,
                                tint = if (isSearchVisible) CyberCyan else StarWhite
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = isSearchVisible,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .height(46.dp)
                                .background(Color(0x22FFFFFF), RoundedCornerShape(23.dp))
                                .border(1.dp, CyberCyan.copy(0.3f), RoundedCornerShape(23.dp))
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = { viewModel.onSearchQueryChange(it) },
                                textStyle = TextStyle(color = StarWhite, fontSize = 14.sp),
                                cursorBrush = SolidColor(CyberCyan),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { inner ->
                                    if (uiState.searchQuery.isEmpty()) {
                                        Text("Search transmissions...", color = StarGray, fontSize = 14.sp)
                                    }
                                    inner()
                                }
                            )
                        }
                    }
                }
            }

            if (uiState.chatRooms.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📡", fontSize = 52.sp)
                        Spacer(Modifier.height(16.dp))
                        Text("No transmissions yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = StarWhite)
                        Text("Mutually orbit a galaxy to start messaging",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StarGray, textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 40.dp))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    // Active Now / Stories Section
                    item {
                        Text(
                            "Active Explorers",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 12.dp),
                            letterSpacing = 2.sp
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(bottom = 20.dp)
                        ) {
                            items(uiState.chatRooms.filter { it.hasPulse || it.isActive }) { room ->
                                val otherIndex = if (room.memberIds.firstOrNull() == uiState.currentUserId) 1 else 0
                                PremiumPulseItem(
                                    name = room.memberNames.getOrNull(otherIndex) ?: "Unknown",
                                    avatarUrl = room.memberAvatarUrls.getOrNull(otherIndex),
                                    hasPulse = room.hasPulse,
                                    isPulseSeen = room.isPulseSeen,
                                    isActive = room.isActive,
                                    onClick = {
                                        if (room.hasPulse) onViewPulse(room.memberIds.getOrNull(otherIndex) ?: "")
                                        else onOpenChat(room.id)
                                    }
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            "Transmissions",
                            style = MaterialTheme.typography.labelMedium,
                            color = StarGray,
                            modifier = Modifier.padding(start = 20.dp, bottom = 12.dp),
                            letterSpacing = 2.sp
                        )
                    }

                    items(
                        uiState.chatRooms.filter { 
                            uiState.searchQuery.isEmpty() || 
                            it.memberNames.any { name -> name.contains(uiState.searchQuery, ignoreCase = true) }
                        }, 
                        key = { it.id }
                    ) { room ->
                        ConversationItem(
                            room          = room,
                            currentUserId = uiState.currentUserId,
                            onClick       = { onOpenChat(room.id) },
                            onPulseClick  = { userId -> onViewPulse(userId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumPulseItem(
    name: String,
    avatarUrl: String?,
    hasPulse: Boolean,
    isPulseSeen: Boolean,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val pulseBorderBrush = if (hasPulse) {
        if (isPulseSeen) {
            Brush.sweepGradient(listOf(StarGray.copy(0.5f), StarGray.copy(0.2f), StarGray.copy(0.5f)))
        } else {
            // Futuristic Green/Cyan gradient for active pulses (Instagram-like but space themed)
            Brush.sweepGradient(listOf(Color(0xFF00E676), CyberCyan, Color(0xFF00E676)))
        }
    } else null

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Pulse Ring
            if (hasPulse) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .drawBehind {
                            drawCircle(
                                brush = pulseBorderBrush!!,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        }
                )
            }
            
            // Avatar
            Box(
                modifier = Modifier
                    .size(58.dp)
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
                        Text(name.take(1).uppercase(), color = NebulaPurple, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Online Indicator (if no pulse or as overlay)
            if (isActive && !hasPulse) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .align(Alignment.BottomEnd)
                        .background(Color(0xFF00E676), CircleShape)
                        .border(2.dp, Color(0xFF050714), CircleShape)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = name.split(" ").first(),
            fontSize = 11.sp,
            color = if (hasPulse && !isPulseSeen) StarWhite else StarGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (hasPulse && !isPulseSeen) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun ConversationItem(
    room          : NebulaChatRoom,
    currentUserId : String,
    onClick       : () -> Unit,
    onPulseClick  : (String) -> Unit
) {
    val otherIndex = if (room.memberIds.firstOrNull() == currentUserId) 1 else 0
    val otherId    = room.memberIds.getOrNull(otherIndex) ?: ""
    val otherName  = room.memberNames.getOrNull(otherIndex) ?: ""
    val otherAvatar= room.memberAvatarUrls.getOrNull(otherIndex)
    val unread     = room.unreadCounts[currentUserId] ?: 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Avatar with Pulse Ring
        Box(
            modifier = Modifier.size(60.dp),
            contentAlignment = Alignment.Center
        ) {
            val pulseBrush = if (room.hasPulse) {
                if (room.isPulseSeen) Brush.sweepGradient(listOf(StarGray.copy(0.3f), StarGray.copy(0.3f)))
                else Brush.sweepGradient(listOf(Color(0xFF00E676), CyberCyan, Color(0xFF00E676)))
            } else null

            if (pulseBrush != null) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .drawBehind {
                            drawCircle(brush = pulseBrush, style = Stroke(width = 2.dp.toPx()))
                        }
                        .clickable { onPulseClick(otherId) }
                )
            }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A1A3E))
                    .border(0.5.dp, Color(0x22FFFFFF), CircleShape)
                    .clickable { 
                        if (room.hasPulse) onPulseClick(otherId) else onClick()
                    }
            ) {
                if (otherAvatar != null) {
                    AsyncImage(model = otherAvatar, contentDescription = null, modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop)
                } else {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(otherName.take(1).uppercase(),
                            color = NebulaPurple, fontSize = 18.sp,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(otherName,
                    style = MaterialTheme.typography.titleMedium,
                    color = StarWhite, fontWeight = if (unread > 0) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                
                if (unread > 0) {
                    Box(Modifier.size(8.dp).background(CyberCyan, CircleShape))
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (room.lastSenderId == currentUserId)
                        "You: ${room.lastMessage}" else room.lastMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (unread > 0) StarWhiteSoft else StarGray,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(" • ${room.lastMessageTime.toRelativeTime()}",
                    style = MaterialTheme.typography.labelSmall, color = StarGray)
            }
        }
    }
}

fun Long.toRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this
    return when {
        diff < 60000 -> "now"
        diff < 3600000 -> "${diff / 60000}m"
        diff < 86400000 -> "${diff / 3600000}h"
        else -> "${diff / 86400000}d"
    }
}
