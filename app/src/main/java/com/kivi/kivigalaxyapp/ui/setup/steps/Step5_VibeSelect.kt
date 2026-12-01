package com.kivi.kivigalaxyapp.ui.setup.steps

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.setup.ProfileSetupViewModel
import com.kivi.kivigalaxyapp.ui.setup.SetupUiState

@Composable
fun Step5_VibeSelect(viewModel: ProfileSetupViewModel, uiState: SetupUiState) {
    val vibes = listOf(
        VibeOption("Futuristic","High tech, neon, cyberpunk cosmos","🤖",
            Color(0xFF00E5FF), Color(0xFF7B2FFF)),
        VibeOption("Minimal","Clean void, pure space, elegant","⬛",
            Color(0xFFFFFFFF), Color(0xFF333333)),
        VibeOption("Cosmic","Deep nebula, colour explosions","🌈",
            Color(0xFFE040FB), Color(0xFFFF6B35)),
        VibeOption("Neon","Glowing city-galaxy, electric","⚡",
            Color(0xFF69F0AE), Color(0xFFFF6D00))
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(vibes) { vibe ->
            val isSelected = uiState.selectedVibe == vibe.name
            val scale by animateFloatAsState(
                if (isSelected) 1.03f else 1f,
                spring(Spring.DampingRatioMediumBouncy), label = "vibe_scale")

            Row(
                modifier = Modifier
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .drawBehind {
                        drawRoundRect(
                            Brush.horizontalGradient(
                                listOf(vibe.color1.copy(0.2f), vibe.color2.copy(0.1f))),
                            cornerRadius = CornerRadius(20.dp.toPx()))
                        drawRoundRect(
                            if (isSelected) vibe.color1.copy(0.8f)
                            else Color(0x33FFFFFF),
                            cornerRadius = CornerRadius(20.dp.toPx()),
                            style = Stroke(if (isSelected) 2.dp.toPx() else 0.5.dp.toPx()))
                    }
                    .clickable { viewModel.updateVibe(vibe.name) }
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(vibe.icon, fontSize = 28.sp)
                Column(Modifier.weight(1f)) {
                    Text(vibe.name, style = MaterialTheme.typography.titleLarge,
                        color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(vibe.description, fontSize = 12.sp,
                        color = Color.White.copy(0.5f))
                }
                if (isSelected) {
                    Box(Modifier.size(24.dp)
                        .background(vibe.color1, CircleShape),
                        Alignment.Center) {
                        Text("✓", fontSize = 12.sp, color = Color.Black,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

data class VibeOption(
    val name: String, val description: String, val icon: String,
    val color1: Color, val color2: Color
)
