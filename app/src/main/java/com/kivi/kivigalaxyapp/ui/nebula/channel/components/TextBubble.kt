package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.nebula.util.toTimeString
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun TextBubble(
    message   : Message,
    isFromMe  : Boolean,
    shape     : RoundedCornerShape,
    onMediaTap : (String, com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType) -> Unit
) {
    val bubbleBg = if (isFromMe)
        Brush.linearGradient(
            listOf(Color(0xFF4A1BB0), Color(0xFF2D0A7A))
        )
    else
        Brush.linearGradient(
            listOf(Color(0xFF141428), Color(0xFF0D0D20))
        )

    val borderColor = if (isFromMe) NebulaPurple.copy(0.4f) else Color(0x22FFFFFF)

    Box(
        modifier = Modifier
            .widthIn(min = 60.dp, max = 280.dp)
            .clip(shape)
            .drawBehind {
                drawRoundRect(
                    bubbleBg,
                    cornerRadius = CornerRadius(18.dp.toPx())
                )
                drawRoundRect(
                    borderColor,
                    cornerRadius = CornerRadius(18.dp.toPx()),
                    style = Stroke(0.5.dp.toPx())
                )
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column {
            // Link preview if URL detected (future expansion)
            // message.linkPreview?.let { preview -> ... }

            if (message.text.isNotEmpty()) {
                ClickableText(
                    text = buildAnnotatedString {
                        append(message.text)
                    },
                    style = TextStyle(
                        color      = if (isFromMe) Color(0xFFE0AAFF) else StarWhiteSoft,
                        fontSize   = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = NunitoFamily
                    ),
                    onClick = { /* handle tap on annotation */ }
                )
            }

            // Timestamp inside bubble (right aligned)
            Text(
                message.timestamp.toTimeString(),
                fontSize = 9.sp,
                color    = if (isFromMe) Color(0xFFE0AAFF).copy(0.5f)
                    else StarGray.copy(0.5f),
                modifier = Modifier.align(Alignment.End)
                    .padding(top = 2.dp)
            )
        }
    }
}
