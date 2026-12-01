package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageStatus
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType
import com.kivi.kivigalaxyapp.ui.nebula.util.toTimeString
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.StarGray

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageItem(
    message       : Message,
    prevMessage   : Message?,
    nextMessage   : Message?,
    currentUserId : String,
    onLongPress   : () -> Unit,
    onReply       : () -> Unit,
    onReactionTap : (String) -> Unit,
    onMediaTap    : (String, MessageType) -> Unit,
    onPostTap     : (String) -> Unit
) {
    val isFromMe = message.senderId == currentUserId
    val showAvatar  = !isFromMe &&
        (nextMessage == null || nextMessage.senderId != message.senderId)
    val showSender  = !isFromMe && message.senderId != prevMessage?.senderId
    val isGrouped   = prevMessage?.senderId == message.senderId &&
        (message.timestamp - (prevMessage.timestamp)) < 60_000L

    val alignment = if (isFromMe) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 8.dp,
                end = 8.dp,
                top = if (isGrouped) 2.dp else 8.dp,
                bottom = 2.dp
            ),
        horizontalAlignment = alignment
    ) {
        // Sender name for group chats
        if (showSender) {
            Text(
                message.senderName,
                fontSize = 11.sp,
                color    = Color(message.senderColor),
                modifier = Modifier.padding(start = 48.dp, end = 48.dp, bottom = 2.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (isFromMe)
                Arrangement.End else Arrangement.Start
        ) {
            // Avatar (left side, grouped at bottom)
            if (!isFromMe) {
                if (showAvatar) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .drawBehind {
                                drawCircle(
                                    Brush.radialGradient(
                                        listOf(
                                            Color(message.senderColor).copy(0.8f),
                                            Color(0xFF050714)
                                        )
                                    )
                                )
                            }
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (message.senderAvatarUrl != null) {
                            AsyncImage(message.senderAvatarUrl, null,
                                Modifier.fillMaxSize(.85f).clip(CircleShape),
                                contentScale = ContentScale.Crop)
                        } else {
                            Text(message.senderName.take(1).uppercase(),
                                color = Color.White, fontSize = 12.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Spacer(Modifier.width(32.dp))
                }
                Spacer(Modifier.width(6.dp))
            }

            Column(horizontalAlignment = alignment) {
                // Reply preview
                message.replyToPreview?.let { reply ->
                    ReplyIndicator(reply = reply, isFromMe = isFromMe)
                }

                // Main bubble
                val bubbleShape = RoundedCornerShape(
                    topStart    = if (isFromMe || isGrouped) 18.dp else 4.dp,
                    topEnd      = if (!isFromMe || isGrouped) 18.dp else 4.dp,
                    bottomStart = 18.dp,
                    bottomEnd   = 18.dp
                )

                Box(
                    modifier = Modifier.combinedClickable(
                        onClick    = {},
                        onLongClick= onLongPress
                    )
                ) {
                    when {
                        message.isDeleted -> DeletedBubble()
                        message.type == MessageType.TEXT ||
                        message.type == MessageType.LINK ->
                            TextBubble(message, isFromMe, bubbleShape, onMediaTap)
                        message.type == MessageType.IMAGE ||
                        message.type == MessageType.MULTI_IMAGE ||
                        message.type == MessageType.VIDEO ->
                            MediaBubble(message, isFromMe, bubbleShape, onMediaTap)
                        message.type == MessageType.VOICE ->
                            VoiceBubble(message, isFromMe, bubbleShape)
                        message.type == MessageType.POST_SHARE ->
                            PlanetShareBubble(message, isFromMe, onPostTap)
                        message.type == MessageType.SYSTEM ->
                            SystemMessage(message)
                        else ->
                            TextBubble(message, isFromMe, bubbleShape, onMediaTap)
                    }
                }

                // Reactions row
                if (message.reactions.isNotEmpty()) {
                    ReactionsRow(
                        reactions     = message.reactions,
                        currentUserId = currentUserId,
                        onTap         = onReactionTap,
                        isFromMe      = isFromMe
                    )
                }

                // Status (sent/delivered/read) — only for my messages
                if (isFromMe) {
                    Row(
                        modifier = Modifier.padding(top = 2.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            message.timestamp.toTimeString(),
                            fontSize = 9.sp, color = StarGray.copy(0.6f)
                        )
                        // Read receipt
                        Text(
                            when (message.status) {
                                MessageStatus.SENDING   -> "○"
                                MessageStatus.SENT      -> "✓"
                                MessageStatus.DELIVERED -> "✓✓"
                                MessageStatus.READ      -> "✓✓"
                                MessageStatus.FAILED    -> "!"
                            },
                            fontSize = 9.sp,
                            color = when (message.status) {
                                MessageStatus.READ    -> CyberCyan
                                MessageStatus.FAILED  -> Color(0xFFFF5252)
                                else                  -> StarGray.copy(0.6f)
                            }
                        )
                    }
                }
            }

            if (isFromMe) Spacer(Modifier.width(6.dp))
        }
    }
}

@Composable
fun DeletedBubble() {
    Box(
        modifier = Modifier
            .background(Color(0x15FFFFFF), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            "This transmission was redacted",
            fontSize = 12.sp,
            color = StarGray.copy(0.6f),
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
        )
    }
}

@Composable
fun SystemMessage(message: Message) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            message.text,
            style = MaterialTheme.typography.labelSmall,
            color = StarGray.copy(0.8f),
            fontSize = 11.sp
        )
    }
}
