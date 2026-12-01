package com.kivi.kivigalaxyapp.ui.avatar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun OutfitOptionsPanel(uiState: AvatarBuilderUiState, viewModel: AvatarBuilderViewModel) {
    val outfitColours = listOf(
        NebulaPurple, CyberCyan, CosmicMagenta, Color(0xFFFFD700),
        Color(0xFF00E676), Color(0xFFFF6D00), Color.White, Color(0xFF1A1A1A)
    )

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Primary Colour", fontSize = 12.sp, color = StarGray)
            Spacer(Modifier.height(12.dp))
            ColorSwatchRow(
                colours = outfitColours,
                selected = Color(uiState.config.outfitColor1),
                onSelect = { color -> viewModel.update { it.copy(outfitColor1 = color.value.toLong()) } }
            )
        }

        item {
            Text("Secondary Colour", fontSize = 12.sp, color = StarGray)
            Spacer(Modifier.height(12.dp))
            ColorSwatchRow(
                colours = outfitColours,
                selected = Color(uiState.config.outfitColor2),
                onSelect = { color -> viewModel.update { it.copy(outfitColor2 = color.value.toLong()) } }
            )
        }

        item {
            Text("Outfit Style", fontSize = 12.sp, color = StarGray)
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.height(120.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(6) { index ->
                    val isSelected = uiState.config.outfitStyle == index
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) CyberCyan.copy(0.2f) else Color(0x11FFFFFF))
                            .border(1.dp, if (isSelected) CyberCyan else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { viewModel.update { it.copy(outfitStyle = index) } },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Style ${index + 1}", color = if (isSelected) CyberCyan else StarWhite, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
