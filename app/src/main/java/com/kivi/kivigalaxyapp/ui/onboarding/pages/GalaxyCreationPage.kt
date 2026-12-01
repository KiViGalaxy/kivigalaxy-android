package com.kivi.kivigalaxyapp.ui.onboarding.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.ui.onboarding.OnboardingViewModel
import com.kivi.kivigalaxyapp.ui.onboarding.components.*
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun GalaxyCreationPage(
    viewModel: OnboardingViewModel,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Step Indicator & Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Back", tint = StarWhite)
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "STEP 4:",
                        style = KiviTypography.labelSmall
                    )
                    Text(
                        text = "Galaxy Creation",
                        style = KiviTypography.titleLarge
                    )
                }

                IconButton(onClick = onNext) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = StarWhite)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Glass Card at the bottom
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "VIBE SELECT",
                        style = KiviTypography.labelSmall
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Galaxy Name with Glow Effect
                    Text(
                        text = state.galaxyName.ifEmpty { "Kishan Galaxy" },
                        style = KiviTypography.headlineMedium.copy(
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "64pt",
                        style = KiviTypography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Vibe chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        OnboardingViewModel.GalaxyVibe.entries.forEach { vibe ->
                            VibeChip(
                                text = vibe.label,
                                isSelected = state.selectedVibe == vibe,
                                onClick = { viewModel.onVibeSelected(vibe) }
                            )
                        }
                    }
                }
            }

            // CTA Button
            GlowButton(
                text = "Enter Your Galaxy",
                onClick = { viewModel.onCompleteOnboarding() }
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
