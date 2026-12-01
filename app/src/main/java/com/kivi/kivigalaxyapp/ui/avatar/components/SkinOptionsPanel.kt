package com.kivi.kivigalaxyapp.ui.avatar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
fun SkinOptionsPanel(uiState: AvatarBuilderUiState, viewModel: AvatarBuilderViewModel) {
    val skinTones = listOf(
        Color(0xFFFDDBB4), Color(0xFFF1C27D), Color(0xFFE0AC69),
        Color(0xFFC68642), Color(0xFF8D5524), Color(0xFF4A2912)
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Skin Tone", fontSize = 12.sp, color = StarGray)
        Spacer(Modifier.height(16.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(skinTones) { index, color ->
                val isSelected = uiState.config.skinTone == index
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = 3.dp,
                            color = if (isSelected) CyberCyan else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { viewModel.update { it.copy(skinTone = index) } }
                )
            }
        }
    }
}
