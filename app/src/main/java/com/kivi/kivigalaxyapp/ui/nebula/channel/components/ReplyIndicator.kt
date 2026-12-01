package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType
import com.kivi.kivigalaxyapp.ui.nebula.data.model.ReplyPreview
import com.kivi.kivigalaxyapp.ui.theme.StarWhiteSoft

@Composable
fun ReplyIndicator(
    reply: ReplyPreview,
    isFromMe: Boolean
) {
    Row(
        modifier = Modifier
            .padding(bottom = 4.dp)
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFromMe) Color(0x33000000) else Color(0x15FFFFFF))
            .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Vertical bar
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp)
                .background(if (isFromMe) Color(0xFFE0AAFF) else Color(0xFF7B2FFF))
        )

        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = reply.senderName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isFromMe) Color(0xFFE0AAFF) else Color(0xFF7B2FFF)
            )
            val previewText = when (reply.type) {
                MessageType.IMAGE -> "📸 Photo"
                MessageType.VIDEO -> "🎬 Video"
                MessageType.VOICE -> "🎙 Voice note"
                else -> reply.text
            }
            Text(
                text = previewText,
                fontSize = 11.sp,
                color = StarWhiteSoft.copy(0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (reply.mediaUrl != null) {
            AsyncImage(
                model = reply.mediaUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}
