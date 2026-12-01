package com.kivi.kivigalaxyapp.ui.explore.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.explore.ExploreTab
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun ExploreTabBar(
    activeTab: ExploreTab,
    onTabSelected: (ExploreTab) -> Unit,
    modifier: Modifier = Modifier
) {
    // Premium Request: Only "Similar Vibe" in top bar
    val tab = ExploreTab.SIMILAR_VIBE
    val label = "Similar Vibe"
    val isActive = activeTab == tab
    
    val textAlpha by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.6f,
        label = "tab_text_vibe"
    )

    Box(
        modifier = modifier
            .wrapContentSize()
            .drawBehind {
                drawRoundRect(
                    color = Color(0xCC050714),
                    cornerRadius = CornerRadius(24.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0x22FFFFFF),
                    cornerRadius = CornerRadius(24.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            .padding(2.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable { onTabSelected(tab) }
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .then(
                    if (isActive) Modifier.background(Color(0x22FFFFFF), RoundedCornerShape(22.dp))
                    else Modifier
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "✨ $label",
                style = KiviTypography.labelLarge,
                color = if (isActive) CyberCyan else StarWhite.copy(alpha = textAlpha),
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp
            )
        }
    }
}
