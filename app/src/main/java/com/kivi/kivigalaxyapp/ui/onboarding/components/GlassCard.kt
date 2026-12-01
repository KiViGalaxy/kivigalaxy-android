package com.kivi.kivigalaxyapp.ui.onboarding.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.ui.theme.GlassBorder
import com.kivi.kivigalaxyapp.ui.theme.GlassDark

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .drawBehind {
                // Fill
                drawRoundRect(
                    color = GlassDark,
                    cornerRadius = CornerRadius(cornerRadius.toPx())
                )
                // Border
                drawRoundRect(
                    color = GlassBorder,
                    cornerRadius = CornerRadius(cornerRadius.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
    ) {
        content()
    }
}
