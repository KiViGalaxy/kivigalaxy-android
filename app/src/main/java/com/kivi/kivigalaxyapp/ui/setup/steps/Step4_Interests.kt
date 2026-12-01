package com.kivi.kivigalaxyapp.ui.setup.steps

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.setup.ProfileSetupViewModel
import com.kivi.kivigalaxyapp.ui.setup.SetupUiState

val ALL_INTERESTS = listOf(
    Interest("🚀","Space Exploration"), Interest("🔭","Astronomy"),
    Interest("🤖","AI & Tech"),         Interest("🎮","Gaming"),
    Interest("🎵","Music"),             Interest("🎨","Art & Design"),
    Interest("📚","Reading"),           Interest("✍️","Writing"),
    Interest("🌍","Travel"),            Interest("🍕","Food"),
    Interest("💪","Fitness"),           Interest("🧘","Mindfulness"),
    Interest("📸","Photography"),       Interest("🎬","Films"),
    Interest("🌿","Nature"),            Interest("💻","Coding"),
    Interest("🎭","Theatre"),           Interest("🏀","Sports"),
    Interest("🧪","Science"),           Interest("💡","Innovation"),
    Interest("🌌","Cosmology"),         Interest("⚡","Physics"),
    Interest("🧬","Biology"),           Interest("🎯","Productivity")
)

data class Interest(val emoji: String, val label: String)

@Composable
fun Step4_Interests(viewModel: ProfileSetupViewModel, uiState: SetupUiState) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Text("Select at least 3 · They shape your galaxy",
            fontSize = 12.sp, color = Color.White.copy(0.45f))

        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement   = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(ALL_INTERESTS, key = { it.label }) { interest ->
                val isSelected = interest.label in uiState.selectedInterests
                val scale by animateFloatAsState(
                    if (isSelected) 1.06f else 1f,
                    spring(Spring.DampingRatioMediumBouncy), label = "int_scale"
                )

                Box(
                    modifier = Modifier
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .fillMaxWidth()
                        .aspectRatio(1.2f)
                        .clip(RoundedCornerShape(16.dp))
                        .drawBehind {
                            drawRoundRect(
                                if (isSelected) Color(0xFF7B2FFF).copy(0.4f)
                                else Color(0x15FFFFFF),
                                cornerRadius = CornerRadius(16.dp.toPx())
                            )
                            drawRoundRect(
                                if (isSelected) Color(0xFF00E5FF).copy(0.8f)
                                else Color(0x33FFFFFF),
                                cornerRadius = CornerRadius(16.dp.toPx()),
                                style = Stroke(if (isSelected) 1.5.dp.toPx() else 0.5.dp.toPx())
                            )
                        }
                        .clickable { viewModel.toggleInterest(interest.label) }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(interest.emoji, fontSize = 22.sp)
                        Text(interest.label,
                            fontSize = 10.sp, color = Color.White,
                            textAlign = TextAlign.Center, maxLines = 2,
                            lineHeight = 14.sp)
                        if (isSelected) {
                            Text("✓", fontSize = 10.sp,
                                color = Color(0xFF00E5FF))
                        }
                    }
                }
            }
        }

        // Selection counter
        val count = uiState.selectedInterests.size
        Text("$count selected${if (count < 3) " · Pick ${3 - count} more" else " ✓"}",
            fontSize = 12.sp,
            color = if (count >= 3) Color(0xFF69F0AE) else Color.White.copy(0.4f),
            modifier = Modifier.padding(vertical = 12.dp).align(Alignment.CenterHorizontally))
    }
}
