package com.kivi.kivigalaxyapp.ui.feed.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.PostReaction
import com.kivi.kivigalaxyapp.ui.theme.StarGray

@Composable
fun ReactionBar(
    post            : CosmicPost,
    myReaction      : PostReaction?,
    onLikeTap       : () -> Unit,
    onLikeLongPress : () -> Unit,
    onComment       : () -> Unit,
    onRepost        : () -> Unit,
    onShare         : () -> Unit
) {
    val haptics = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // COMMENT
        ActionIcon(
            icon = Icons.Outlined.ChatBubbleOutline,
            count = post.commentCount,
            color = StarGray,
            onClick = onComment
        )

        // REPOST
        ActionIcon(
            icon = Icons.Outlined.Repeat,
            count = post.repostCount,
            color = if (post.isRepost) Color(0xFF00BA7C) else StarGray,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onRepost()
            }
        )

        // LIKE / ORBIT (Instagram-Standard Implementation)
        val isLiked = myReaction != null
        val isHeart = myReaction?.emoji == "❤"

        ActionIcon(
            // Use filled heart for liked state, outlined for default
            icon = if (!isLiked) Icons.Outlined.FavoriteBorder else Icons.Filled.Favorite,
            // If it's a standard heart reaction, we use the vector icon for a premium red look
            emoji = if (isHeart) null else myReaction?.emoji,
            count = post.reactionCount,
            // Professional Instagram Red: #ED4956
            color = if (isLiked) Color(0xFFED4956) else StarGray,
            isActive = isLiked,
            onClick = {
                // Premium haptic pop
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onLikeTap()
            },
            onLongClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onLikeLongPress()
            }
        )

        // VIEWS
        ActionIcon(
            icon = Icons.Outlined.BarChart,
            count = post.viewCount,
            color = StarGray,
            onClick = { }
        )

        // SHARE
        ActionIcon(
            icon = Icons.Outlined.Share,
            count = 0,
            color = StarGray,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onShare()
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ActionIcon(
    icon: ImageVector,
    emoji: String? = null,
    count: Int,
    color: Color,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    isActive: Boolean = false
) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.25f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "scale"
    )

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (emoji != null) {
            Text(
                text = emoji,
                fontSize = 20.sp,
                modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp).graphicsLayer { scaleX = scale; scaleY = scale }
            )
        }
        
        if (count > 0) {
            Text(
                text = formatCount(count),
                fontSize = 12.sp,
                color = color,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

private fun formatCount(count: Int) = when {
    count >= 1_000_000 -> "${count / 1_000_000}M"
    count >= 1_000 -> "${(count / 100).toDouble() / 10}K"
    else -> count.toString()
}
