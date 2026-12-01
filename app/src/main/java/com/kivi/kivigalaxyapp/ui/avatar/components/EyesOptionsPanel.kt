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

@Composable
fun EyesOptionsPanel(uiState: AvatarBuilderUiState, viewModel: AvatarBuilderViewModel) {
    val eyeColors = listOf(
        Color(0xFF5D3A1A), Color(0xFF3A7A3A), Color(0xFF2A5E8A),
        Color(0xFF888888), Color(0xFF8B4513), Color(0xFF1A1A1A),
        Color(0xFF00E5FF), Color(0xFF7B2FFF), Color(0xFFFFD700), Color(0xFF00E676)
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Eye Color", fontSize = 12.sp, color = StarGray)
        Spacer(Modifier.height(12.dp))
        ColorSwatchRow(
            colours = eyeColors,
            selected = eyeColors.getOrElse(uiState.config.eyeColor) { eyeColors[0] },
            onSelect = { color -> 
                val index = eyeColors.indexOf(color)
                viewModel.update { it.copy(eyeColor = index) }
            }
        )
        
        Spacer(Modifier.height(20.dp))
        Text("Eyebrow Shape", fontSize = 12.sp, color = StarGray)
        Spacer(Modifier.height(12.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(4) { index ->
                val isSelected = uiState.config.eyebrowShape == index
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) CyberCyan.copy(0.2f) else Color(0x11FFFFFF))
                        .border(1.dp, if (isSelected) CyberCyan else Color.Transparent, RoundedCornerShape(8.dp))
                        .clickable { viewModel.update { it.copy(eyebrowShape = index) } },
                    contentAlignment = Alignment.Center
                ) {
                    Text("${index + 1}", color = if (isSelected) CyberCyan else Color.White)
                }
            }
        }
    }
}
