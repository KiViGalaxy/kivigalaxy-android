package com.kivi.kivigalaxyapp.ui.avatar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.avatar.AvatarBuilderUiState
import com.kivi.kivigalaxyapp.ui.avatar.AvatarBuilderViewModel
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun HairOptionsPanel(uiState: AvatarBuilderUiState, viewModel: AvatarBuilderViewModel) {
    val hairColours = listOf(
        Color(0xFF1A1A1A), Color(0xFF3B1F0A), Color(0xFF6B3A1F),
        Color(0xFFD4A853), Color(0xFFB03A2E), Color(0xFF9E9E9E),
        Color(0xFFF5F5F5), Color(0xFF8B4513), Color(0xFF2F4F4F),
        Color(0xFF191970), Color(0xFF00E5FF), Color(0xFF7B2FFF),
        Color(0xFFE040FB), Color(0xFFFFD700), Color(0xFF00E676), Color(0xFFFF6D00)
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Hair Colour", fontSize = 12.sp, color = StarGray)
        Spacer(Modifier.height(12.dp))
        ColorSwatchRow(
            colours = hairColours,
            selected = hairColours.getOrElse(uiState.config.hairColor) { hairColours[0] },
            onSelect = { color ->
                val index = hairColours.indexOf(color)
                viewModel.update { it.copy(hairColor = index) }
            }
        )

        Spacer(Modifier.height(20.dp))
        Text("Hair Style", fontSize = 12.sp, color = StarGray)
        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(11) { index ->
                val isSelected = uiState.config.hairStyle == index
                Box(
                    modifier = Modifier
                        .height(50.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) CyberCyan.copy(0.2f) else Color(0x11FFFFFF))
                        .border(1.dp, if (isSelected) CyberCyan else Color.Transparent, RoundedCornerShape(8.dp))
                        .clickable { viewModel.update { it.copy(hairStyle = index) } },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Style ${index + 1}", color = if (isSelected) CyberCyan else StarWhite, fontSize = 13.sp)
                }
            }
        }
    }
}
