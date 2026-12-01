package com.kivi.kivigalaxyapp.ui.chat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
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
import com.kivi.kivigalaxyapp.data.model.MediaType
import com.kivi.kivigalaxyapp.data.model.NebulaMessage
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.nebula.components.TypingDotsInline
import com.kivi.kivigalaxyapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NebulaChatScreen(
    roomId   : String,
    viewModel: ChatViewModel = hiltViewModel(),
    onBack   : () -> Unit,
    onViewProfile: (String) -> Unit = {},
    onViewPulse: (String) -> Unit = {}
) {
    val uiState    by viewModel.uiState.collectAsStateWithLifecycle()
    val listState  = rememberLazyListState()
    var messageText by remember { mutableStateOf("") }
    var replyingTo  by remember { mutableStateOf<NebulaMessage?>(null) }
    var showMenu    by remember { mutableStateOf(false) }
    var showComingSoon by remember { mutableStateOf(false) }
    
    val mediaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.sendMedia(roomId, it, MediaType.IMAGE) }
    }

    LaunchedEffect(roomId) { viewModel.loadChat(roomId) }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    if (showComingSoon) {
        QuantumComingSoonDialog(onDismiss = { showComingSoon = false })
    }

    Box(Modifier.fillMaxSize()) {
        HyperSpaceBackground(intensity = 0.35f)

        Column(Modifier.fillMaxSize()) {
            // ── PREMIUM FIXED HEADER (Instagram Style) ──────────────────────────
            Surface(
                color = Color(0xCC050714),
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = StarWhite)
                    }

                    // Avatar with Pulse Ring
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.hasPulse) {
                            val pulseBrush = if (uiState.isPulseSeen) 
                                Brush.sweepGradient(listOf(StarGray.copy(0.4f), StarGray.copy(0.4f)))
                            else 
                                Brush.sweepGradient(listOf(Color(0xFF00E676), CyberCyan, Color(0xFF00E676)))

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .drawBehind {
                                        drawCircle(brush = pulseBrush, style = Stroke(2.dp.toPx()))
                                    }
                                    .clickable { onViewPulse(uiState.otherId ?: "") }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1A1A3E))
                                .clickable { 
                                    if (uiState.hasPulse) onViewPulse(uiState.otherId ?: "") 
                                    else onViewProfile(uiState.otherId ?: "") 
                                }
                        ) {
                            uiState.otherAvatarUrl?.let {
                                AsyncImage(
                                    model = it, 
                                    contentDescription = null, 
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } ?: Box(Modifier.fillMaxSize(), Alignment.Center) {
                                Text(
                                    uiState.otherName.take(1).uppercase(),
                                    color = CyberCyan, 
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (uiState.isOtherOnline && !uiState.hasPulse) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(Color(0xFF00E676), CircleShape)
                                    .border(1.5.dp, Color(0xFF050714), CircleShape)
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(
                        Modifier
                            .weight(1f)
                            .clickable { onViewProfile(uiState.otherId ?: "") },
                        horizontalAlignment = Alignment.CenterHorizontally // Centered exactly like IG
                    ) {
                        // Premium Logic: Limit to first 2 words if too long
                        val displayName = remember(uiState.otherName) {
                            val words = uiState.otherName.split(" ")
                            if (words.size > 2) "${words[0]} ${words[1]}..." else uiState.otherName
                        }
                        
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = StarWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (uiState.isOtherOnline) "ACTIVE NOW" else uiState.lastSeen.uppercase(),
                            fontSize = 8.sp,
                            letterSpacing = 1.sp,
                            color = if (uiState.isOtherOnline) CyberCyan else StarGray,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Futuristic Call Icons
                    IconButton(onClick = { showComingSoon = true }) {
                        Icon(Icons.Default.Call, null, tint = StarWhite, modifier = Modifier.size(22.dp))
                    }
                    IconButton(onClick = { showComingSoon = true }) {
                        Icon(Icons.Default.Videocam, null, tint = StarWhite, modifier = Modifier.size(24.dp))
                    }

                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, null, tint = StarWhite)
                        }
                        
                        // Play Store UGC Compliance: Report/Block
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(Color(0xFF1A1A3E))
                        ) {
                            DropdownMenuItem(
                                text = { Text("Report Transmission", color = Color.White) },
                                leadingIcon = { Icon(Icons.Outlined.Flag, null, tint = Color.Red) },
                                onClick = { showMenu = false /* Show report dialog */ }
                            )
                            DropdownMenuItem(
                                text = { Text("Block Explorer", color = Color.White) },
                                leadingIcon = { Icon(Icons.Outlined.Block, null, tint = Color.Red) },
                                onClick = { showMenu = false /* Handle block */ }
                            )
                        }
                    }
                }
            }

            // Messages
            LazyColumn(
                state  = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(uiState.messages, key = { _, m -> m.id }) { i, message ->
                    val showDate = i == 0 || !isSameDay(message.timestamp, uiState.messages[i-1].timestamp)
                    if (showDate) {
                        DateSeparator(message.timestamp)
                    }

                    MessageBubble(
                        message      = message,
                        isFromMe     = message.senderId == uiState.currentUserId,
                        onReact      = { emoji -> viewModel.reactToMessage(message.id, emoji) },
                        onReply      = { replyingTo = message }
                    )
                }

                if (uiState.otherIsTyping) {
                    item { TypingIndicator() }
                }
            }

            if (replyingTo != null) {
                ReplyPreview(replyingTo!!, onDismiss = { replyingTo = null })
            }

            ChatInputBar(
                text         = messageText,
                onTextChange = {
                    messageText = it
                    viewModel.onTyping(roomId)
                },
                onSend       = {
                    if (messageText.isNotEmpty()) {
                        viewModel.sendMessage(
                            roomId = roomId,
                            text      = messageText,
                            replyToId = replyingTo?.id,
                            replyPreview = replyingTo?.text?.take(60)
                        )
                        messageText = ""
                        replyingTo  = null
                    }
                },
                onMediaTap   = {
                    mediaLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )
        }
    }
}

@Composable
fun QuantumComingSoonDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0A0C1A),
        title = {
            Text(
                "QUANTUM BRIDGE RESTRICTED",
                style = MaterialTheme.typography.titleMedium,
                color = CyberCyan,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        },
        text = {
            Text(
                "Direct audio and visual transmissions are currently undergoing stabilization. High-bandwidth neural links will be available in the next galactic cycle.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarGray
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("INITIATING WAIT", color = CyberCyan, fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.border(1.dp, CyberCyan.copy(0.3f), RoundedCornerShape(12.dp))
    )
}

@Composable
fun DateSeparator(timestamp: Long) {
    Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), Alignment.Center) {
        Text(
            text = formatDate(timestamp),
            fontSize = 10.sp, 
            color = StarGray.copy(0.8f),
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .background(Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MessageBubble(
    message   : NebulaMessage,
    isFromMe  : Boolean,
    onReact   : (String) -> Unit,
    onReply   : () -> Unit
) {
    val bubbleColor  = if (isFromMe) NebulaPurple.copy(0.55f) else Color(0xFF1A1A3E)
    val bubbleBorder = if (isFromMe) PurpleGlow.copy(0.3f)   else Color(0x22FFFFFF)
    val textColor    = if (isFromMe) Color(0xFFE0AAFF)        else StarWhiteSoft
    val alignment    = if (isFromMe) Alignment.End            else Alignment.Start

    Column(
        modifier  = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        if (message.replyToId != null && message.replyPreview != null) {
            ReplyBubble(message.replyPreview, alignment)
        }

        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .drawBehind {
                    drawRoundRect(
                        bubbleColor,
                        cornerRadius = CornerRadius(20.dp.toPx())
                    )
                    drawRoundRect(
                        bubbleBorder,
                        cornerRadius = CornerRadius(20.dp.toPx()),
                        style = Stroke(0.5.dp.toPx())
                    )
                }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                if (message.mediaUrl != null) {
                    MediaTransmission(url = message.mediaUrl, type = message.mediaType)
                    if (message.text.isNotEmpty()) Spacer(Modifier.height(6.dp))
                }

                if (message.text.isNotEmpty()) {
                    Text(message.text, color = textColor, fontSize = 14.sp, lineHeight = 20.sp)
                }

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(formatTime(message.timestamp), fontSize = 10.sp, color = StarGray.copy(0.6f))
                    if (isFromMe) {
                        Text(if (message.isRead) "✓✓" else "✓",
                            fontSize = 10.sp, color = if (message.isRead) CyberCyan else StarGray.copy(0.6f))
                    }
                }
            }
        }
    }
}

@Composable
fun TypingIndicator() {
    Row(
        modifier = Modifier.padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFF1A1A3E)))
        TypingDotsInline()
    }
}

@Composable
fun MediaTransmission(url: String, type: MediaType) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
    ) {
        AsyncImage(
            model = url,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        if (type == MediaType.VIDEO) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("▶", color = Color.White, fontSize = 40.sp)
            }
        }
    }
}

@Composable
fun ReplyBubble(text: String, alignment: Alignment.Horizontal) {
    Box(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .background(Color(0x15FFFFFF), RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.width(2.dp).fillMaxHeight().background(CyberCyan.copy(0.6f)))
            Text(text, fontSize = 11.sp, color = StarGray, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun ReplyPreview(message: NebulaMessage, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xCC050714)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(3.dp).height(32.dp).background(CyberCyan, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(message.senderName, fontSize = 11.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
            Text(message.text.take(60), fontSize = 12.sp, color = StarGray, maxLines = 1)
        }
        IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, null, tint = StarGray, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun ChatInputBar(
    text        : String,
    onTextChange: (String) -> Unit,
    onSend      : () -> Unit,
    onMediaTap  : () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .background(Color(0xEE050714))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(
            onClick = onMediaTap,
            modifier = Modifier.background(Color(0x22FFFFFF), CircleShape).size(36.dp)
        ) { 
            Text("🪐", fontSize = 18.sp) 
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .background(Color(0x11FFFFFF), RoundedCornerShape(24.dp))
                .border(0.5.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                textStyle = TextStyle(color = StarWhite, fontSize = 14.sp),
                cursorBrush = SolidColor(CyberCyan),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (text.isEmpty()) {
                        Text("Signal transmission...", color = StarGray, fontSize = 14.sp)
                    }
                    inner()
                }
            )
        }

        IconButton(
            onClick = onSend,
            enabled = text.isNotEmpty(),
            modifier = Modifier
                .size(40.dp)
                .background(
                    if (text.isNotEmpty()) CyberCyan else Color(0x22FFFFFF), 
                    CircleShape
                )
        ) {
            Icon(
                Icons.Default.Send, 
                null, 
                tint = if (text.isNotEmpty()) Color.Black else StarGray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun isSameDay(t1: Long, t2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = t1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = t2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
           cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}
