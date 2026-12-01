package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.StarWhite
import kotlinx.coroutines.launch

@Composable
fun CosmicReactionSheet(
    message       : Message,
    currentUserId : String,
    onReact       : (String) -> Unit,
    onReply       : () -> Unit,
    onCopy        : () -> Unit,
    onDelete      : () -> Unit,
    onUnsend      : () -> Unit,
    isMine        : Boolean,
    onDismiss     : () -> Unit
) {
    val sheetOffset = remember { Animatable(400f) }
    val backdropAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { backdropAlpha.animateTo(1f, tween(200)) }
        launch { sheetOffset.animateTo(0f, spring(Spring.DampingRatioMediumBouncy)) }
    }

    BackHandler { 
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = backdropAlpha.value }
            .drawBehind { drawRect(Color(0x77000000)) }
            .clickable { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer { translationY = sheetOffset.value }
                .fillMaxWidth()
                .drawBehind {
                    drawRoundRect(
                        Color(0xF5060818),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx())
                    )
                    drawRoundRect(
                        Color(0x33FFFFFF),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
                        style = Stroke(0.5.dp.toPx())
                    )
                }
                .clickable(enabled = false) {}
                .padding(top = 8.dp, bottom = 32.dp)
        ) {
            // Handle
            Box(
                Modifier
                    .width(36.dp).height(4.dp)
                    .background(Color(0x44FFFFFF), RoundedCornerShape(2.dp))
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 8.dp)
            )

            Spacer(Modifier.height(12.dp))

            // ── REACTION ORBS ────────────────────────────────────────
            val reactions = listOf("❤️","😂","😮","😢","🔥","🌌","⭐","💫","🪐","⚡")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(reactions) { emoji ->
                    val myReaction = message.reactions[emoji]?.contains(currentUserId) == true
                    val scale by animateFloatAsState(
                        if (myReaction) 1.3f else 1f,
                        spring(Spring.DampingRatioMediumBouncy), label = "r_scale"
                    )
                    Box(
                        modifier = Modifier
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .size(48.dp)
                            .drawBehind {
                                if (myReaction) {
                                    drawCircle(CyberCyan.copy(0.20f))
                                    drawCircle(CyberCyan.copy(0.5f),
                                        style = Stroke(1.dp.toPx()))
                                } else {
                                    drawCircle(Color(0x22FFFFFF))
                                }
                            }
                            .clickable { onReact(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 26.sp)
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = Color(0x18FFFFFF), thickness = 0.5.dp,
                modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(4.dp))

            // ── ACTION ROWS ──────────────────────────────────────────
            val actions = buildList {
                add(Triple("↩️", "Echo (Reply)", onReply))
                if (message.type == MessageType.TEXT) {
                    add(Triple("📋", "Copy Transmission", onCopy))
                }
                if (isMine) {
                    add(Triple("🌀", "Unsend for Everyone", onUnsend))
                    add(Triple("🗑", "Delete for Me", onDelete))
                } else {
                    add(Triple("🚩", "Report Signal", { /* report */ }))
                }
            }

            actions.forEach { (icon, label, action) ->
                val isDestructive = label.contains("Delete") ||
                    label.contains("Unsend")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { action(); onDismiss() }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(icon, fontSize = 20.sp)
                    Text(
                        label,
                        style     = MaterialTheme.typography.titleLarge,
                        color     = if (isDestructive)
                            Color(0xFFFF5252) else StarWhite
                    )
                }
                if (actions.last().second != label) {
                    HorizontalDivider(color = Color(0x10FFFFFF), thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 20.dp))
                }
            }
        }
    }
}
