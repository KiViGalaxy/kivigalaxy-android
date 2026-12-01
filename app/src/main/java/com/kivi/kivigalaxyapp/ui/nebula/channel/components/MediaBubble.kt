package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType
import com.kivi.kivigalaxyapp.ui.nebula.util.formatDuration

@Composable
fun MediaBubble(
    message  : Message,
    isFromMe : Boolean,
    shape    : RoundedCornerShape,
    onTap    : (String, MessageType) -> Unit
) {
    val urls = if (message.mediaUrls.isNotEmpty()) message.mediaUrls
        else listOfNotNull(message.mediaUrl)

    Box(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .clip(shape)
    ) {
        when {
            urls.size == 1 -> {
                // Single image / video
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(
                            if (message.mediaWidth > 0 && message.mediaHeight > 0)
                                message.mediaWidth.toFloat() / message.mediaHeight
                            else 1f
                        )
                        .clip(shape)
                        .clickable { onTap(urls[0], message.type) }
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(urls[0])
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Video play overlay
                    if (message.type == MessageType.VIDEO) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x44000000)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .drawBehind {
                                        drawCircle(Color(0x88000000))
                                        drawCircle(
                                            Color.White.copy(0.15f),
                                            style = Stroke(1.5.dp.toPx())
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("▶", fontSize = 22.sp, color = Color.White)
                            }

                            // Duration
                            message.mediaDuration?.let { dur ->
                                Text(
                                    formatDuration(dur),
                                    fontSize = 11.sp, color = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                        .background(Color(0x88000000),
                                            RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Nova burst indicator
                    if (message.isNovaBurst) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                                .background(Color(0x88000000), RoundedCornerShape(8.dp))
                                .padding(4.dp)
                        ) {
                            Text("💥 Nova Burst", fontSize = 9.sp, color = Color.White)
                        }
                    }
                }
            }

            urls.size in 2..4 -> {
                // Multi-image grid
                val rows = urls.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    rows.forEach { rowUrls ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            rowUrls.forEach { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable { onTap(url, MessageType.IMAGE) },
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
