package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun PlanetShareBubble(
    message  : Message,
    isFromMe : Boolean,
    onPostTap: (String) -> Unit
) {
    val preview = message.sharedPostPreview ?: return
    val planetColor = Color(preview.planetColor)

    Column(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .clip(RoundedCornerShape(18.dp))
            .drawBehind {
                drawRoundRect(Color(0xFF0D0D20),
                    cornerRadius = CornerRadius(18.dp.toPx()))
                drawRoundRect(planetColor.copy(0.4f),
                    cornerRadius = CornerRadius(18.dp.toPx()),
                    style = Stroke(1.dp.toPx()))
            }
            .clickable { onPostTap(preview.postId) }
    ) {
        // Post thumbnail / planet visual
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .drawBehind {
                    drawRoundRect(
                        Brush.radialGradient(
                            listOf(
                                planetColor.copy(0.4f),
                                planetColor.copy(0.1f),
                                Color.Transparent
                            ),
                            Offset(size.width * .5f, size.height * .5f),
                            size.maxDimension * .7f
                        ),
                        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (preview.thumbnailUrl != null) {
                AsyncImage(preview.thumbnailUrl, null,
                    Modifier.fillMaxSize().clip(
                        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
                    contentScale = ContentScale.Crop, alpha = 0.75f)
            }

            // Planet orb overlay
            Canvas(modifier = Modifier.size(72.dp)) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(
                            planetColor.copy(0.9f),
                            planetColor.copy(0.4f),
                            Color.Transparent
                        ),
                        Offset(size.width*.35f, size.height*.3f),
                        size.minDimension*.75f
                    )
                )
                drawCircle(Color.White.copy(0.15f),
                    size.minDimension*.18f,
                    Offset(size.width*.32f, size.height*.28f))
            }
        }

        // Post info
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.size(32.dp).drawBehind {
                drawCircle(Brush.radialGradient(
                    listOf(planetColor.copy(.8f), Color(0xFF050714))))
            }, Alignment.Center) {
                Text(preview.authorName.take(1).uppercase(),
                    color = Color.White, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                Text(preview.authorName,
                    fontSize = 12.sp, color = StarWhite,
                    fontWeight = FontWeight.SemiBold)
                Text(preview.text,
                    fontSize = 12.sp, color = StarGray,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp)
            }
        }
    }
}
