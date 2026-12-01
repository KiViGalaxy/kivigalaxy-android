package com.kivi.kivigalaxyapp.ui.feed.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhiteSoft

@Composable
fun QuotePostCard(
    postId: String,
    // In a real app, we'd fetch the post or pass it in. 
    // For now, we'll assume it's passed or handled by a parent state.
    post: CosmicPost? = null 
) {
    if (post == null) return

    Box(modifier = Modifier
        .fillMaxWidth()
        .drawBehind {
            drawRoundRect(Color(0x22FFFFFF),
                cornerRadius = CornerRadius(12.dp.toPx()))
            drawRoundRect(NebulaPurple.copy(0.4f),
                cornerRadius = CornerRadius(12.dp.toPx()),
                style = Stroke(0.5.dp.toPx()))
        }
        .padding(12.dp)) {
        Column {
            Text("${post.authorName} · ${post.authorGalaxyName}",
                fontSize = 11.sp, color = StarGray)
            Spacer(Modifier.height(4.dp))
            Text(post.text, fontSize = 13.sp,
                color = StarWhiteSoft, maxLines = 3,
                overflow = TextOverflow.Ellipsis)
        }
    }
}
