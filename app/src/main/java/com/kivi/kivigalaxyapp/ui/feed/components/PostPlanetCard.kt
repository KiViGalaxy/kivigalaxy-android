package com.kivi.kivigalaxyapp.ui.feed.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.PostReaction
import com.kivi.kivigalaxyapp.ui.theme.*

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PostPlanetCard(
    post            : CosmicPost,
    currentUserId   : String,
    myReaction      : PostReaction?,
    onReact         : (String) -> Unit,
    onComment       : () -> Unit,
    onRepost        : () -> Unit,
    onShare         : () -> Unit,
    onMore          : () -> Unit,
    onAuthorTap     : () -> Unit,
    onImageTap      : (String) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier        : Modifier = Modifier
) {
    var showReactionPicker by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // --- AVATAR ---
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(post.planetColor).copy(alpha = 0.1f))
                    .border(1.5.dp, Color(post.planetColor).copy(alpha = 0.5f), CircleShape)
                    .clickable { onAuthorTap() },
                contentAlignment = Alignment.Center
            ) {
                if (!post.authorAvatarUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = post.authorAvatarUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = post.authorName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = StarWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // --- CONTENT AREA ---
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = StarWhite
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "@${post.authorName.lowercase().replace(" ", "")} • ${post.timestamp.toRelativeTime()}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = StarGray,
                                fontSize = 13.sp
                            ),
                            maxLines = 1
                        )
                    }

                    Box {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More",
                            tint = StarGray,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable { showMenu = true }
                                .padding(4.dp)
                        )

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier
                                .background(DeepSpace)
                                .border(0.5.dp, StarGray.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        ) {
                            DropdownMenuItem(
                                text = { Text("Copy Link", color = StarWhite) },
                                leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, tint = StarGray) },
                                onClick = {
                                    clipboardManager.setText(AnnotatedString("https://kivigalaxy.app/transmission/${post.id}"))
                                    showMenu = false
                                }
                            )
                            if (post.authorId != currentUserId) {
                                DropdownMenuItem(
                                    text = { Text("Follow @${post.authorName}", color = StarWhite) },
                                    leadingIcon = { Icon(Icons.Outlined.PersonAdd, null, tint = StarGray) },
                                    onClick = { showMenu = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("Report Post", color = StarWhite) },
                                    leadingIcon = { Icon(Icons.Outlined.Flag, null, tint = StarGray) },
                                    onClick = {
                                        onMore()
                                        showMenu = false
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Delete Transmission", color = Color.Red) },
                                    leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = Color.Red) },
                                    onClick = {
                                        onMore()
                                        showMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = post.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = StarWhiteSoft,
                        lineHeight = 22.sp,
                        letterSpacing = 0.2.sp
                    )
                )

                if (post.mediaUrls.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    PostMediaGrid(
                        urls = post.mediaUrls,
                        postId = post.id,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onImageTap = onImageTap
                    )
                }

                Spacer(Modifier.height(12.dp))

                ReactionBar(
                    post = post,
                    myReaction = myReaction,
                    onLikeTap = { onReact("❤") },
                    onLikeLongPress = { showReactionPicker = true },
                    onComment = onComment,
                    onRepost = onRepost,
                    onShare = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Check out this cosmic transmission from ${post.authorName}: ${post.text}\n\nJoin the galaxy: https://kivigalaxy.app/post/${post.id}")
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Cosmic Transmission"))
                        onShare()
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = showReactionPicker,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                ReactionOrbPicker(
                    currentReaction = myReaction?.emoji,
                    onReactionSelected = { emoji ->
                        onReact(emoji)
                        showReactionPicker = false
                    }
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 12.dp), thickness = 0.5.dp, color = Color.White.copy(alpha = 0.1f))
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PostMediaGrid(
    urls: List<String>,
    postId: String,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onImageTap: (String) -> Unit
) {
    val shape = RoundedCornerShape(16.dp)

    val content = @Composable {
        when (urls.size) {
            1 -> {
                AsyncImage(
                    model = urls[0],
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.77f)
                        .clip(shape)
                        .background(Color.DarkGray)
                        .then(
                            if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                                with(sharedTransitionScope) {
                                    Modifier.sharedElement(
                                        rememberSharedContentState(key = "media_${urls[0]}"),
                                        animatedVisibilityScope = animatedVisibilityScope
                                    )
                                }
                            } else Modifier
                        )
                        .clickable { onImageTap(urls[0]) },
                    contentScale = ContentScale.Crop
                )
            }
            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().height(180.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        urls.take(2).forEach { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(shape)
                                    .then(
                                        if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                                            with(sharedTransitionScope) {
                                                Modifier.sharedElement(
                                                    rememberSharedContentState(key = "media_$url"),
                                                    animatedVisibilityScope = animatedVisibilityScope
                                                )
                                            }
                                        } else Modifier
                                    )
                                    .clickable { onImageTap(url) },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }
    }
    content()
}

private fun Long.toRelativeTime(): String {
    val diff = System.currentTimeMillis() - this
    return when {
        diff < 60000 -> "now"
        diff < 3600000 -> "${diff / 60000}m"
        diff < 86400000 -> "${diff / 3600000}h"
        else -> "${diff / 86400000}d"
    }
}
