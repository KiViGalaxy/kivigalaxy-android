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
fun AccessoriesPanel(uiState: AvatarBuilderUiState, viewModel: AvatarBuilderViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Glasses", fontSize = 12.sp, color = StarGray)
        Spacer(Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AccessoryChip("None", uiState.config.glasses == -1) {
                    viewModel.update { it.copy(glasses = -1) }
                }
            }
            items(5) { index ->
                AccessoryChip("Style ${index + 1}", uiState.config.glasses == index) {
                    viewModel.update { it.copy(glasses = index) }
                }
            }
        }
    }
}

@Composable
fun AccessoryChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) CyberCyan.copy(0.15f) else Color(0x11FFFFFF))
            .border(
                width = 1.dp,
                color = if (isSelected) CyberCyan else Color(0x22FFFFFF),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) CyberCyan else StarWhite,
            fontSize = 13.sp
        )
    }
}
