package com.kivi.kivigalaxyapp.ui.setup.steps

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.setup.ProfileSetupViewModel
import com.kivi.kivigalaxyapp.ui.setup.SetupUiState
import com.kivi.kivigalaxyapp.ui.theme.NunitoFamily

@Composable
fun Step3_BioGalaxy(viewModel: ProfileSetupViewModel, uiState: SetupUiState) {
    var bio by remember { mutableStateOf(uiState.bio) }
    val maxBio = 150

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Bio text area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .drawBehind {
                    drawRoundRect(Color(0xFF0D1035),
                        cornerRadius = CornerRadius(16.dp.toPx()))
                    drawRoundRect(Color(0xFF00E5FF).copy(if (bio.isNotEmpty()) 0.35f else 0.15f),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(1.dp.toPx()))
                }
                .padding(14.dp)
        ) {
            BasicTextField(
                value = bio,
                onValueChange = {
                    if (it.length <= maxBio) { bio = it; viewModel.updateBio(it) }
                },
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp,
                    fontFamily = NunitoFamily, lineHeight = 22.sp),
                cursorBrush = SolidColor(Color(0xFF00E5FF)),
                modifier = Modifier.fillMaxSize(),
                decorationBox = { inner ->
                    if (bio.isEmpty()) Text(
                        "Tell the universe who you are...\nWhat pulls your gravity? ✨",
                        color = Color.White.copy(0.3f), fontSize = 14.sp,
                        lineHeight = 22.sp)
                    inner()
                }
            )

            // Character counter
            Text("${bio.length}/$maxBio",
                fontSize = 11.sp,
                color = if (bio.length > 130) Color(0xFFFFD740) else Color.White.copy(0.3f),
                modifier = Modifier.align(Alignment.BottomEnd))
        }

        // Mood selector
        Text("Current cosmic mood",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(0.5f), letterSpacing = 1.sp)

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val moods = listOf("🌌","⚡","🔥","💫","🌙","🚀","🪐","⭐","🌠","✨")
            items(moods) { mood ->
                val isSelected = uiState.moodEmoji == mood
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .drawBehind {
                            if (isSelected) {
                                drawCircle(Color(0xFF00E5FF).copy(0.2f))
                                drawCircle(Color(0xFF00E5FF).copy(0.6f),
                                    style = Stroke(1.5.dp.toPx()))
                            } else {
                                drawCircle(Color(0x22FFFFFF))
                            }
                        }
                        .clickable { viewModel.updateMood(mood) },
                    contentAlignment = Alignment.Center
                ) { Text(mood, fontSize = 22.sp) }
            }
        }
    }
}
