package com.kivi.kivigalaxyapp.ui.galaxy.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.theme.CosmicMagenta

@Composable
fun MutualMemberOrb(
    member: PublicGalaxy,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = rememberInfiniteTransition(label = "mm")
    val glow by t.animateFloat(
        initialValue = .35f,
        targetValue = .80f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
        label = "mm_g"
    )

    Box(
        modifier = modifier
            .size(32.dp)
            .clickable(onClick = onTap)
            .drawBehind {
                drawCircle(CosmicMagenta.copy(glow * .22f), size.minDimension * .60f)
                drawCircle(Color(0xFF1A0A2E))
                drawCircle(CosmicMagenta.copy(.55f), style = Stroke(1.dp.toPx()))
            },
        contentAlignment = Alignment.Center
    ) {
        if (member.avatarUrl != null) {
            AsyncImage(
                model = member.avatarUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize(.8f)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = member.ownerName.take(1).uppercase(),
                fontSize = 10.sp,
                color = CosmicMagenta
            )
        }
    }
}
