package com.kivi.kivigalaxyapp.ui.profile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple
import com.kivi.kivigalaxyapp.ui.theme.PurpleGlow
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GravityInterestsSection(interests: List<String>, onEdit: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("🌌", fontSize = 14.sp)
                Text(
                    "What pulls my gravity",
                    style      = MaterialTheme.typography.titleLarge,
                    color      = StarWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.sp
                )
            }
            Text(
                "Edit",
                fontSize = 12.sp,
                color    = CyberCyan,
                modifier = Modifier.clickable(onClick = onEdit)
            )
        }

        Spacer(Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement   = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            interests.forEach { interest ->
                val emoji = interestEmoji(interest)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .drawBehind {
                            drawRoundRect(NebulaPurple.copy(0.15f),
                                cornerRadius = CornerRadius(20.dp.toPx()))
                            drawRoundRect(NebulaPurple.copy(0.4f),
                                cornerRadius = CornerRadius(20.dp.toPx()),
                                style = Stroke(0.5.dp.toPx()))
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "$emoji $interest",
                        fontSize = 12.sp,
                        color    = PurpleGlow
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        HorizontalDivider(color = Color(0x15FFFFFF), thickness = 0.5.dp)
    }
}

fun interestEmoji(interest: String): String = when (interest) {
    "Space Exploration" -> "🚀"
    "Astronomy"         -> "🔭"
    "AI & Tech"         -> "🤖"
    "Gaming"            -> "🎮"
    "Music"             -> "🎵"
    "Art & Design"      -> "🎨"
    "Reading"           -> "📚"
    "Writing"           -> "✍️"
    "Travel"            -> "🌍"
    "Food"              -> "🍕"
    "Fitness"           -> "💪"
    "Mindfulness"       -> "🧘"
    "Photography"       -> "📸"
    "Films"             -> "🎬"
    "Nature"            -> "🌿"
    "Coding"            -> "💻"
    "Science"           -> "🧪"
    "Cosmology"         -> "🌌"
    "Physics"           -> "⚡"
    "Innovation"        -> "💡"
    else -> "✨"
}
