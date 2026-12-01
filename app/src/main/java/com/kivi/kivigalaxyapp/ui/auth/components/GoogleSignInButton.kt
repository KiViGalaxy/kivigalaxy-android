package com.kivi.kivigalaxyapp.ui.auth.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun GoogleSignInButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (isPressed) .96f else 1f,
        spring(Spring.DampingRatioMediumBouncy), label = "google_scale"
    )

    Row(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .drawBehind {
                drawRoundRect(Color(0xFF1E1E3A), cornerRadius = CornerRadius(27.dp.toPx()))
                drawRoundRect(Color(0x44FFFFFF), cornerRadius = CornerRadius(27.dp.toPx()),
                    style = Stroke(1.dp.toPx()))
            }
            .clickable(interactionSource, null, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Google G icon (painted with Canvas)
        Canvas(modifier = Modifier.size(22.dp)) {
            val cx = size.width / 2f; val cy = size.height / 2f; val r = size.minDimension / 2f
            // G shape — 4 colored arcs
            drawArc(Color(0xFF4285F4), -10f, 130f, false, Offset(cx-r,cy-r),
                Size(r*2,r*2), style=Stroke(3.dp.toPx()))
            drawArc(Color(0xFF34A853), 120f, 120f, false, Offset(cx-r,cy-r),
                Size(r*2,r*2), style=Stroke(3.dp.toPx()))
            drawArc(Color(0xFFFBBC05), 240f, 60f, false, Offset(cx-r,cy-r),
                Size(r*2,r*2), style=Stroke(3.dp.toPx()))
            drawArc(Color(0xFFEA4335), 300f, 60f, false, Offset(cx-r,cy-r),
                Size(r*2,r*2), style=Stroke(3.dp.toPx()))
            // Horizontal bar of G
            drawLine(Color(0xFF4285F4), Offset(cx, cy), Offset(cx+r*.85f, cy), 3.dp.toPx())
        }

        Spacer(Modifier.width(12.dp))

        Text("Continue with Google",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White, fontWeight = FontWeight.Medium)
    }
}
