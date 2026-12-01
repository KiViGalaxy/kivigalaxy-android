package com.kivi.kivigalaxyapp.ui.feed.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PulseViewerScreen(
    pulses: List<CosmicPost>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onReact: (CosmicPost, String) -> Unit, 
    onReply: (CosmicPost, String) -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(initialIndex) }
    val currentPulse = pulses.getOrNull(currentIndex) ?: return
    
    var isLiked by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(currentIndex) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 5000, easing = LinearEasing)
        )
        if (currentIndex < pulses.size - 1) {
            currentIndex++
        } else {
            onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val x = offset.x
                    val width = size.width
                    if (x < width / 3) {
                        // Previous
                        if (currentIndex > 0) currentIndex--
                    } else if (x > width * 2 / 3) {
                        // Next
                        if (currentIndex < pulses.size - 1) currentIndex++
                        else onDismiss()
                    }
                }
            }
    ) {
        // Full screen media
        AsyncImage(
            model = currentPulse.mediaUrls.firstOrNull(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Futuristic Overlay Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.7f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.8f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Progress Bars Row (Instagram Style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pulses.forEachIndexed { index, _ ->
                    LinearProgressIndicator(
                        progress = { 
                            when {
                                index < currentIndex -> 1f
                                index == currentIndex -> progress.value
                                else -> 0f
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape),
                        color = CyberCyan,
                        trackColor = Color.White.copy(alpha = 0.3f),
                    )
                }
            }

            // Header: Author info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = currentPulse.authorAvatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
                Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(
                        text = currentPulse.authorName,
                        color = StarWhite,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OrbitronFamily,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "@${currentPulse.authorName.lowercase().replace(" ","")}",
                        color = CyberCyan,
                        fontSize = 10.sp,
                        fontFamily = OrbitronFamily
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = StarWhite)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Caption
            if (currentPulse.text.isNotBlank()) {
                Text(
                    text = currentPulse.text,
                    color = StarWhite,
                    modifier = Modifier.padding(16.dp),
                    fontSize = 16.sp
                )
            }

            // Interaction Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = { Text("Reply to Pulse...", color = Color.Gray, fontSize = 14.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(0.1f),
                        unfocusedContainerColor = Color.White.copy(0.1f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = CyberCyan,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp)
                )

                IconButton(onClick = {
                    if (replyText.isNotBlank()) {
                        onReply(currentPulse, replyText)
                        replyText = ""
                    }
                }) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = StarWhite)
                }

                IconButton(onClick = { 
                    isLiked = !isLiked
                    if (isLiked) onReact(currentPulse, "❤️")
                }) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) Color.Red else StarWhite
                    )
                }
            }
            
            // Quick Reactions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("🔥", "🙌", "😍", "😮", "😢", "👏").forEach { emoji ->
                    Text(
                        text = emoji,
                        modifier = Modifier
                            .clickable { onReact(currentPulse, emoji) }
                            .padding(8.dp),
                        fontSize = 24.sp
                    )
                }
            }
        }
    }
}
