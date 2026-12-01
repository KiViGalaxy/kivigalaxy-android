package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan

@Composable
fun ReactionsRow(
    reactions: Map<String, List<String>>,
    currentUserId: String,
    onTap: (String) -> Unit,
    isFromMe: Boolean
) {
    Row(
        modifier = Modifier
            .padding(top = 2.dp)
            .padding(horizontal = 4.dp),
        horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        reactions.forEach { (emoji, userIds) ->
            val isMyReaction = userIds.contains(currentUserId)
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isMyReaction) CyberCyan.copy(0.15f) else Color(0x15FFFFFF))
                    .border(
                        0.5.dp,
                        if (isMyReaction) CyberCyan.copy(0.5f) else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onTap(emoji) }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(emoji, fontSize = 12.sp)
                    if (userIds.size > 1) {
                        Text(
                            text = userIds.size.toString(),
                            fontSize = 10.sp,
                            color = if (isMyReaction) CyberCyan else Color.White.copy(0.7f)
                        )
                    }
                }
            }
        }
    }
}
