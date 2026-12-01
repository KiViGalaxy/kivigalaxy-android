package com.kivi.kivigalaxyapp.ui.onboarding.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.ui.onboarding.OnboardingViewModel
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlassCard
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.onboarding.components.VibeChip
import com.kivi.kivigalaxyapp.ui.theme.KiviTypography

@Composable
fun VibeSelectPage(
    viewModel: OnboardingViewModel,
    onNext: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(64.dp))
        
        Text(
            text = "STEP 3:",
            style = KiviTypography.labelSmall
        )
        Text(
            text = "Select Your Vibe",
            style = KiviTypography.headlineMedium
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "GALAXY RESONANCE",
                    style = KiviTypography.labelSmall
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Grid-like layout for vibes
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        VibeChip(
                            text = OnboardingViewModel.GalaxyVibe.MINIMAL.label,
                            isSelected = state.selectedVibe == OnboardingViewModel.GalaxyVibe.MINIMAL,
                            onClick = { viewModel.onVibeSelected(OnboardingViewModel.GalaxyVibe.MINIMAL) },
                            modifier = Modifier.weight(1f)
                        )
                        VibeChip(
                            text = OnboardingViewModel.GalaxyVibe.CREATIVE.label,
                            isSelected = state.selectedVibe == OnboardingViewModel.GalaxyVibe.CREATIVE,
                            onClick = { viewModel.onVibeSelected(OnboardingViewModel.GalaxyVibe.CREATIVE) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        VibeChip(
                            text = OnboardingViewModel.GalaxyVibe.FUTURISTIC.label,
                            isSelected = state.selectedVibe == OnboardingViewModel.GalaxyVibe.FUTURISTIC,
                            onClick = { viewModel.onVibeSelected(OnboardingViewModel.GalaxyVibe.FUTURISTIC) },
                            modifier = Modifier.weight(1f)
                        )
                        VibeChip(
                            text = OnboardingViewModel.GalaxyVibe.CHAOTIC.label,
                            isSelected = state.selectedVibe == OnboardingViewModel.GalaxyVibe.CHAOTIC,
                            onClick = { viewModel.onVibeSelected(OnboardingViewModel.GalaxyVibe.CHAOTIC) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Each vibe changes the physics and colors\nof your personal space.",
                    style = KiviTypography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        GlowButton(
            text = "Set Resonance",
            onClick = onNext
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}
