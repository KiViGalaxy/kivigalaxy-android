package com.kivi.kivigalaxyapp.ui.feed.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.PostComment
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun CommentSheet(
    post       : CosmicPost,
    comments   : List<PostComment>,
    currentUserId: String,
    onPostComment: (String, String?) -> Unit, // text, parentId
    onDismiss  : () -> Unit
) {
    val sheetOffset = remember { Animatable(600f) }
    LaunchedEffect(Unit) {
        sheetOffset.animateTo(0f,
            spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
    }

    var replyingTo by remember { mutableStateOf<PostComment?>(null) }
    var commentText by remember { mutableStateOf("") }

    BackHandler { onDismiss() }

    Box(Modifier.fillMaxSize()
        .drawBehind { drawRect(Color(0x88000000)) }
        .clickable { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer { translationY = sheetOffset.value }
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .drawBehind {
                    drawRoundRect(Color(0xF5050714),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()))
                    drawRoundRect(Color(0x33FFFFFF),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
                        style = Stroke(0.5.dp.toPx()))
                }
                .clickable(enabled = false) {}
        ) {
            // Handle bar
            Box(Modifier.width(36.dp).height(4.dp)
                .background(Color(0x55FFFFFF), RoundedCornerShape(2.dp))
                .align(Alignment.CenterHorizontally)
                .padding(top = 12.dp))

            Spacer(Modifier.height(16.dp))

            // Header
            Row(Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("Thought Threads",
                    style = KiviTypography.titleLarge,
                    color = StarWhite, fontFamily = OrbitronFamily)
                Spacer(Modifier.weight(1f))
                Text("${post.commentCount} thoughts",
                    style = KiviTypography.labelSmall, color = StarGray)
            }

            Spacer(Modifier.height(16.dp))

            // Original post preview
            Box(modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .drawBehind {
                    drawRoundRect(Color(0x22FFFFFF),
                        cornerRadius = CornerRadius(12.dp.toPx()))
                }
                .padding(12.dp)) {
                Text(post.text,
                    style = KiviTypography.bodyMedium,
                    color = StarWhiteSoft, maxLines = 3,
                    overflow = TextOverflow.Ellipsis)
            }

            Spacer(Modifier.height(16.dp))

            // Comments list
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(comments, key = { it.id }) { comment ->
                    CommentItem(
                        comment    = comment,
                        isReply    = comment.parentCommentId != null,
                        onReply    = { replyingTo = comment },
                        onReact    = { /* add reaction to comment */ }
                    )
                    // Nested replies
                    val replies = comments.filter { it.parentCommentId == comment.id }
                    replies.forEach { reply ->
                        CommentItem(
                            comment = reply,
                            isReply = true,
                            onReply = { replyingTo = comment },
                            onReact = {}
                        )
                    }
                }
            }

            // Reply indicator
            if (replyingTo != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NebulaPurple.copy(0.15f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Replying to ${replyingTo!!.authorName}",
                        fontSize = 12.sp, color = PurpleGlow,
                        modifier = Modifier.weight(1f))
                    IconButton(onClick = { replyingTo = null }) {
                        Icon(Icons.Default.Close, null, tint = StarGray,
                            modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Comment input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BasicTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    modifier = Modifier
                        .weight(1f)
                        .drawBehind {
                            drawRoundRect(Color(0x33FFFFFF),
                                cornerRadius = CornerRadius(20.dp.toPx()))
                            drawRoundRect(CyberCyan.copy(0.3f),
                                cornerRadius = CornerRadius(20.dp.toPx()),
                                style = Stroke(0.8.dp.toPx()))
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    textStyle = TextStyle(color = StarWhite, fontSize = 14.sp),
                    cursorBrush = SolidColor(CyberCyan),
                    decorationBox = { inner ->
                        if (commentText.isEmpty()) Text("Add your thought...",
                            color = StarGray, fontSize = 14.sp)
                        inner()
                    }
                )

                // Send button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .drawBehind {
                            drawCircle(if (commentText.isNotEmpty())
                                CyberCyan else Color(0x33FFFFFF))
                        }
                        .clickable(enabled = commentText.isNotEmpty()) {
                            onPostComment(commentText, replyingTo?.id)
                            commentText = ""
                            replyingTo = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Send, null,
                        tint = if (commentText.isNotEmpty())
                            Color(0xFF050714) else StarGray,
                        modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun CommentItem(
    comment : PostComment,
    isReply : Boolean,
    onReply : () -> Unit,
    onReact : () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (isReply) 32.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Avatar
        Box(
            modifier = Modifier.size(34.dp)
                .drawBehind {
                    drawCircle(NebulaPurple.copy(0.4f))
                    drawCircle(NebulaPurple.copy(0.5f),
                        style = Stroke(1.dp.toPx()))
                },
            contentAlignment = Alignment.Center
        ) {
            if (comment.authorAvatarUrl != null) {
                AsyncImage(comment.authorAvatarUrl, null,
                    Modifier.fillMaxSize().padding(2.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop)
            } else {
                Text(comment.authorName.take(1).uppercase(),
                    fontSize = 12.sp, color = PurpleGlow,
                    fontWeight = FontWeight.Bold)
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(comment.authorName,
                    fontSize = 13.sp, color = StarWhite,
                    fontWeight = FontWeight.SemiBold)
                Text(comment.timestamp.toRelativeTime(),
                    fontSize = 11.sp, color = StarGray)
            }
            Spacer(Modifier.height(3.dp))
            Text(comment.text,
                fontSize = 13.sp, color = StarWhiteSoft, lineHeight = 19.sp)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("⭐ ${comment.reactionCount}",
                    fontSize = 11.sp, color = StarGray,
                    modifier = Modifier.clickable { onReact() })
                Text("Reply",
                    fontSize = 11.sp, color = CyberCyan,
                    modifier = Modifier.clickable { onReply() })
            }
        }
    }
}

private fun Long.toRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this
    return when {
        diff < 60000 -> "now"
        diff < 3600000 -> "${diff / 60000}m"
        diff < 86400000 -> "${diff / 3600000}h"
        else -> "${diff / 86400000}d"
    }
}
