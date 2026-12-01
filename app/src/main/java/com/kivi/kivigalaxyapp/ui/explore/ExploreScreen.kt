package com.kivi.kivigalaxyapp.ui.explore

import android.Manifest
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.kivi.kivigalaxyapp.ui.explore.components.*
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.theme.StarGray

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val locationPermissionState = rememberPermissionState(
        permission = Manifest.permission.ACCESS_COARSE_LOCATION
    ) { granted ->
        if (granted) {
            viewModel.switchTab(ExploreTab.NEARBY)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1: Background
        HyperSpaceBackground(modifier = Modifier.fillMaxSize())

        // Layer 2: Main Content
        Box(modifier = Modifier.fillMaxSize()) {
            if (uiState.isLoading && uiState.galaxies.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.Cyan)
                }
            } else if (uiState.galaxies.isEmpty()) {
                EmptySpaceState(tab = uiState.activeTab)
            } else {
                SpaceCanvas(
                    galaxies = uiState.galaxies,
                    onGalaxyTap = { viewModel.onGalaxySelected(it) }
                )
            }
        }

        // Layer 3: Controls
        Box(modifier = Modifier.fillMaxSize()) {
            // Tab Bar
            ExploreTabBar(
                activeTab = uiState.activeTab,
                onTabSelected = { tab ->
                    if (tab == ExploreTab.NEARBY && !locationPermissionState.status.isGranted) {
                        locationPermissionState.launchPermissionRequest()
                    } else {
                        viewModel.switchTab(tab)
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp)
            )

            // Refresh Button
            IconButton(
                onClick = { viewModel.switchTab(uiState.activeTab) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 64.dp, end = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh",
                    tint = Color.White
                )
            }
        }

        // Layer 4: Detail Overlay
        if (uiState.showDetailSheet && uiState.selectedGalaxy != null) {
            GalaxyDetailSheet(
                galaxy = uiState.selectedGalaxy!!,
                onVisit = { viewModel.enterVisitMode(uiState.selectedGalaxy!!) },
                onDismiss = { viewModel.dismissDetail() }
            )
        }

        // Layer 5: Visit Galaxy Screen Overlay
        AnimatedVisibility(
            visible = uiState.isVisiting,
            enter = scaleIn(initialScale = 0.3f, animationSpec = tween(600)) + fadeIn(tween(400)),
            exit = scaleOut(targetScale = 0.3f) + fadeOut(tween(300))
        ) {
            uiState.visitingGalaxy?.let { galaxy ->
                VisitGalaxyScreen(
                    userId = galaxy.userId,
                    onBack = { viewModel.exitVisitMode() }
                )
            }
        }
    }
}

@Composable
fun EmptySpaceState(tab: ExploreTab) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🌌", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(16.dp))
        Text(
            text = when (tab) {
                ExploreTab.NEARBY -> "No galaxies nearby yet.\nBe the first in your area."
                ExploreTab.SIMILAR_VIBE -> "No other similar galaxies yet.\nInvite friends to join."
                ExploreTab.TRENDING -> "The universe is still forming..."
                ExploreTab.MY_GALAXY -> "Your galaxy is waiting for its first star."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = StarGray,
            textAlign = TextAlign.Center
        )
    }
}
