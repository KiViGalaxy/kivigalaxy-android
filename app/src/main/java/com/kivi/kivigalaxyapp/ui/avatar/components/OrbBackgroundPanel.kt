package com.kivi.kivigalaxyapp.ui.avatar.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.avatar.AvatarBuilderUiState
import com.kivi.kivigalaxyapp.ui.avatar.AvatarBuilderViewModel
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun OrbBackgroundPanel(uiState: AvatarBuilderUiState, viewModel: AvatarBuilderViewModel) {
    val backgrounds = listOf(
        "Deep Space" to listOf(Color(0xFF060D20), Color(0xFF0A1230)),
        "Nebula Purple" to listOf(NebulaPurple.copy(0.7f), Color(0xFF1A0A2E)),
        "Cyber Cyan" to listOf(CyberCyan.copy(0.5f), Color(0xFF051A1A)),
        "Midnight Blue" to listOf(Color(0xFF0A1628), Color(0xFF151F40)),
        "Emerald Void" to listOf(Color(0xFF003322), Color(0xFF004433)),
        "Absolute Zero" to listOf(Color.Black, Color(0xFF050714))
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Select Orb Environment",
                style = MaterialTheme.typography.labelSmall,
                color = StarGray,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        itemsIndexed(backgrounds) { index, (name, colors) ->
            val isSelected = uiState.config.orbBackground == index
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .drawBehind {
                        if (isSelected) {
                            drawRoundRect(
                                CyberCyan.copy(0.1f),
                                cornerRadius = CornerRadius(12.dp.toPx())
                            )
                            drawRoundRect(
                                CyberCyan.copy(0.4f),
                                cornerRadius = CornerRadius(12.dp.toPx()),
                                style = Stroke(1.dp.toPx())
                            )
                        } else {
                            drawRoundRect(
                                Color(0x08FFFFFF),
                                cornerRadius = CornerRadius(12.dp.toPx())
                            )
                        }
                    }
                    .clickable { viewModel.update { it.copy(orbBackground = index) } }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Preview Orb
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .drawBehind {
                            drawCircle(Brush.radialGradient(colors))
                            drawCircle(Color.White.copy(0.2f), style = Stroke(1.dp.toPx()))
                        }
                )

                Text(
                    text = name,
                    color = if (isSelected) StarWhite else StarGray,
                    fontSize = 15.sp,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (isSelected) {
                    Spacer(Modifier.weight(1f))
                    Text("✓", color = CyberCyan, fontSize = 16.sp)
                }
            }
        }
    }
}
