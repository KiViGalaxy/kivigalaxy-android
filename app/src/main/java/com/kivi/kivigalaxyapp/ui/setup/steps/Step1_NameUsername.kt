package com.kivi.kivigalaxyapp.ui.setup.steps

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.auth.components.CosmicTextField
import com.kivi.kivigalaxyapp.ui.setup.ProfileSetupViewModel
import com.kivi.kivigalaxyapp.ui.setup.SetupUiState
import com.kivi.kivigalaxyapp.ui.setup.UsernameStatus
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily

@Composable
fun Step1_NameUsername(viewModel: ProfileSetupViewModel, uiState: SetupUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Section Header
        Column {
            Text(
                "IDENTITY GENESIS",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF00E5FF).copy(.5f),
                letterSpacing = 2.sp,
                fontFamily = OrbitronFamily
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Establish your presence in the Kivi Galaxy. Your username is your unique frequency across the void.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(.6f),
                lineHeight = 18.sp
            )
        }

        Spacer(Modifier.height(8.dp))

        // Display Name Field
        CosmicTextField(
            value = uiState.displayName,
            onValueChange = { viewModel.updateNameUsername(it, uiState.username) },
            label = "Display Name",
            icon = "✨",
            modifier = Modifier.fillMaxWidth()
        )

        // Username Field with enhanced feedback
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CosmicTextField(
                value = uiState.username,
                onValueChange = { viewModel.updateNameUsername(uiState.displayName, it) },
                label = "Galaxy Username",
                icon = "@",
                errorMessage = if (uiState.usernameStatus == UsernameStatus.TAKEN) uiState.usernameError else null,
                modifier = Modifier.fillMaxWidth()
            )

            // Status Indicator & Suggestions
            AnimatedVisibility(
                visible = uiState.username.length >= 3,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (uiState.usernameStatus) {
                            UsernameStatus.CHECKING -> {
                                CircularProgressIndicator(
                                    color = Color(0xFF00E5FF),
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 1.5.dp
                                )
                                Text("Scanning neural network...", fontSize = 12.sp, color = Color.White.copy(.6f))
                            }
                            UsernameStatus.AVAILABLE -> {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xFF69F0AE))
                                )
                                Text("Frequency clear: @${uiState.username}",
                                    fontSize = 12.sp, color = Color(0xFF69F0AE))
                            }
                            UsernameStatus.TAKEN -> {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xFFFF5252))
                                )
                                Text("Frequency occupied",
                                    fontSize = 12.sp, color = Color(0xFFFF5252))
                            }
                            UsernameStatus.IDLE -> {}
                        }
                    }

                    // Instagram-style Suggestions
                    if (uiState.usernameStatus == UsernameStatus.TAKEN && uiState.usernameSuggestions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "SUGGESTED ALTERNATIVES",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(.4f),
                                letterSpacing = 1.sp
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 4.dp)
                            ) {
                                items(uiState.usernameSuggestions) { suggestion ->
                                    UsernameSuggestionChip(
                                        suggestion = suggestion,
                                        onClick = { viewModel.selectUsernameSuggestion(suggestion) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Galaxy Name (Auto-generated or custom)
        CosmicTextField(
            value = uiState.galaxyName,
            onValueChange = { viewModel.updateGalaxyName(it) },
            label = "Personal Galaxy Name",
            icon = "🌌",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))
        
        // Futuristic Info Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(0.03f))
                .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("🛰️", fontSize = 20.sp)
                Text(
                    "Your identity is encrypted and broadcasted across the Kivi network. Choose wisely, explorer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(.4f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun UsernameSuggestionChip(suggestion: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(0.05f))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(Color(0xFF7B2FFF).copy(.3f), Color(0xFF00E5FF).copy(.3f))),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = "@$suggestion",
            color = Color(0xFF00E5FF),
            fontSize = 12.sp,
            fontFamily = OrbitronFamily,
            letterSpacing = 0.5.sp
        )
    }
}
