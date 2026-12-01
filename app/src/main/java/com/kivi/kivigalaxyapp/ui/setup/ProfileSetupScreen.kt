package com.kivi.kivigalaxyapp.ui.setup

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.onboarding.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.setup.steps.*
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily

@Composable
fun ProfileSetupScreen(
    viewModel    : ProfileSetupViewModel = hiltViewModel(),
    onSetupComplete: () -> Unit
) {
    val uiState  by viewModel.uiState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { 7 })

    LaunchedEffect(uiState.currentStep) {
        pagerState.animateScrollToPage(uiState.currentStep,
            animationSpec = spring(Spring.DampingRatioMediumBouncy))
    }

    LaunchedEffect(uiState.setupComplete) {
        if (uiState.setupComplete) onSetupComplete()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HyperSpaceBackground(intensity = 0.6f)

        Column(Modifier.fillMaxSize()) {
            // ── TOP NAVIGATION ─────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.currentStep > 0 && uiState.currentStep < 6) {
                    PremiumBackButton(onClick = { viewModel.previousStep() })
                } else {
                    Spacer(Modifier.size(40.dp))
                }
                
                Spacer(Modifier.weight(1f))
                
                // Optional: Close or Help icon could go here
            }

            // ── PROGRESS BAR ─────────────────────────────────────────
            SetupProgressBar(
                currentStep = uiState.currentStep,
                totalSteps  = 7,
                modifier    = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            )

            // ── STEP LABEL ───────────────────────────────────────────
            Text(
                text = stepLabel(uiState.currentStep),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF00E5FF).copy(.7f),
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stepTitle(uiState.currentStep),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontFamily = OrbitronFamily,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(Modifier.height(16.dp))

            // ── STEP CONTENT ─────────────────────────────────────────
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = false,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> Step1_NameUsername(viewModel, uiState)
                    1 -> Step2_PhotoAvatar(viewModel, uiState)
                    2 -> Step3_BioGalaxy(viewModel, uiState)
                    3 -> Step4_Interests(viewModel, uiState)
                    4 -> Step5_VibeSelect(viewModel, uiState)
                    5 -> Step6_SuggestedFollow(viewModel, uiState)
                    6 -> Step7_Completion(viewModel, uiState)
                }
            }

            // ── NAVIGATION BUTTONS ───────────────────────────────────
            if (uiState.currentStep < 6) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left spacer where Back button used to be
                    Spacer(Modifier.width(40.dp))

                    // Skip (only on non-mandatory steps)
                    if (uiState.currentStep in listOf(1, 2, 5)) {
                        TextButton(onClick = { viewModel.nextStep() }) {
                            Text("Skip Stage", color = Color.White.copy(.4f), style = MaterialTheme.typography.labelLarge)
                        }
                    } else Spacer(Modifier.width(80.dp))

                    GlowButton(
                        text    = if (uiState.currentStep == 5) "FINISH SETUP" else "CONTINUE →",
                        onClick = { viewModel.nextStep() },
                        enabled = viewModel.canProceed(uiState)
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumBackButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(0.05f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = Color(0xFF00E5FF),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SetupProgressBar(currentStep: Int, totalSteps: Int, modifier: Modifier = Modifier) {
    val progress by animateFloatAsState(
        (currentStep + 1f) / totalSteps,
        animationSpec = spring(Spring.DampingRatioMediumBouncy),
        label = "setup_progress"
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("MISSION PROGRESS",
                fontSize = 10.sp, color = Color.White.copy(.4f), fontFamily = OrbitronFamily)
            Text("${((progress) * 100).toInt()}%",
                fontSize = 10.sp, color = Color(0xFF00E5FF).copy(.7f), fontFamily = OrbitronFamily)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth().height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0x1AFFFFFF))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress).fillMaxHeight()
                    .background(Brush.horizontalGradient(
                        listOf(Color(0xFF7B2FFF), Color(0xFF00E5FF))))
            )
        }
    }
}

private fun stepLabel(step: Int) = when (step) {
    0 -> "CORE_ID_01"
    1 -> "VISUAL_AVATAR_02"
    2 -> "NEURAL_BIO_03"
    3 -> "GRAVITY_INTERESTS_04"
    4 -> "VIBE_SPECTRUM_05"
    5 -> "ORBITAL_NETWORK_06"
    6 -> "FINAL_IGNITION_07"
    else -> ""
}

private fun stepTitle(step: Int) = when (step) {
    0 -> "Who are you?"
    1 -> "Your galaxy avatar"
    2 -> "Tell your universe"
    3 -> "What pulls your gravity?"
    4 -> "Choose your vibe"
    5 -> "Galaxies to orbit"
    6 -> "You're ready!"
    else -> ""
}
