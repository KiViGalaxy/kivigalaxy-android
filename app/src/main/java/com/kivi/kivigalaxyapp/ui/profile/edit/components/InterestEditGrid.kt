package com.kivi.kivigalaxyapp.ui.profile.edit.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.profile.components.interestEmoji
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple
import com.kivi.kivigalaxyapp.ui.theme.PurpleGlow
import com.kivi.kivigalaxyapp.ui.theme.StarGray

@Composable
fun InterestEditGrid(
    selected: List<String>,
    onToggle: (String) -> Unit
) {
    val allInterests = listOf(
        "Space Exploration", "Astronomy", "AI & Tech", "Gaming",
        "Music", "Art & Design", "Reading", "Writing",
        "Travel", "Food", "Fitness", "Mindfulness",
        "Photography", "Films", "Nature", "Coding",
        "Science", "Cosmology", "Physics", "Innovation"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            allInterests.forEach { interest ->
                val isSelected = selected.contains(interest)
                val emoji = interestEmoji(interest)
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .drawBehind {
                            if (isSelected) {
                                drawRoundRect(NebulaPurple.copy(0.4f),
                                    cornerRadius = CornerRadius(20.dp.toPx()))
                                drawRoundRect(PurpleGlow,
                                    cornerRadius = CornerRadius(20.dp.toPx()),
                                    style = Stroke(1.dp.toPx()))
                            } else {
                                drawRoundRect(Color(0x10FFFFFF),
                                    cornerRadius = CornerRadius(20.dp.toPx()))
                                drawRoundRect(Color(0x22FFFFFF),
                                    cornerRadius = CornerRadius(20.dp.toPx()),
                                    style = Stroke(0.5.dp.toPx()))
                            }
                        }
                        .clickable { onToggle(interest) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        "$emoji $interest",
                        fontSize = 12.sp,
                        color = if (isSelected) PurpleGlow else StarGray
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow(
    horizontalArrangement: Arrangement.Horizontal,
    verticalArrangement: Arrangement.Vertical,
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = { content() }
    )
}
