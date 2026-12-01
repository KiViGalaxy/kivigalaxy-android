package com.kivi.kivigalaxyapp.ui.galaxy.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.FeedItem
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import kotlin.math.abs

@Composable
fun FeedItemNode(
    item: FeedItem,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = rememberInfiniteTransition(label = "fi_${item.id}")

    val bob by t.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600 + (abs(item.id.hashCode()) % 1100), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(abs(item.id.hashCode()) % 2200)
        ), label = "fi_bob"
    )

    val foreignGlow by t.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fi_glow"
    )

    Column(
        modifier = modifier
            .offset(y = bob.dp)
            .clickable(onClick = onTap),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(60.dp)) {
            // Foreign-galaxy pulsing ring
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(item.planetColorHex).copy(alpha = foreignGlow * 0.28f),
                    radius = size.minDimension * 0.54f,
                    style = Stroke(1.2.dp.toPx())
                )
            }

            // Content — mini planet in their colour
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val c = Color(item.planetColorHex)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c.copy(.9f), c.copy(.4f), c.copy(.12f)),
                        center = Offset(size.width * .35f, size.height * .30f),
                        radius = size.minDimension * .75f
                    )
                )
                // Highlight
                drawCircle(
                    color = Color.White.copy(.16f),
                    radius = size.minDimension * .18f,
                    center = Offset(size.width * .32f, size.height * .28f)
                )
            }

            // Image thumbnail overlay if available
            if (item.previewImageUrl != null) {
                AsyncImage(
                    model = item.previewImageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                    alpha = 0.7f
                )
            }

            // Author avatar badge — bottom-left
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.BottomStart)
                    .clip(CircleShape)
                    .border(1.dp, CyberCyan.copy(.55f), CircleShape)
                    .background(Color(0xFF0A0E2A))
            ) {
                if (item.authorAvatarUrl != null) {
                    AsyncImage(
                        model = item.authorAvatarUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(
                            text = item.authorName.take(1).uppercase(),
                            fontSize = 8.sp,
                            color = CyberCyan
                        )
                    }
                }
            }
        }

        // Author name pill
        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier
            .drawBehind {
                drawRoundRect(Color(0xBB050714), cornerRadius = CornerRadius(8.dp.toPx()))
            }
            .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = item.authorName,
                fontSize = 8.sp,
                color = StarGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
