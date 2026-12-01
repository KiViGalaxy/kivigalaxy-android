package com.kivi.kivigalaxyapp.ui.core

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.avatar.AvatarBuilderScreen
import com.kivi.kivigalaxyapp.ui.core.tabs.CustomiseTab
import com.kivi.kivigalaxyapp.ui.core.tabs.ProfileTab
import com.kivi.kivigalaxyapp.ui.core.tabs.SettingsTab
import com.kivi.kivigalaxyapp.ui.galaxy.components.LogoutDialog
import com.kivi.kivigalaxyapp.ui.onboarding.components.GalaxyBackground
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun CoreScreen(
    viewModel: CoreViewModel = hiltViewModel(),
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        GalaxyBackground(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(52.dp))
            
            // Header
            Text(
                text = "The Core",
                style = MaterialTheme.typography.headlineMedium,
                color = StarWhite,
                fontFamily = OrbitronFamily,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            TabRow(
                selectedTabIndex = uiState.selectedTab.ordinal,
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = CyberCyan,
                divider = {},
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab.ordinal]),
                        color = CyberCyan
                    )
                }
            ) {
                CoreTab.entries.forEach { tab ->
                    Tab(
                        selected = uiState.selectedTab == tab,
                        onClick = { viewModel.onTabSelected(tab) },
                        text = {
                            Text(
                                tab.name.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (uiState.selectedTab == tab) StarWhite else StarGray
                            )
                        }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (uiState.selectedTab) {
                    CoreTab.PROFILE -> ProfileTab(
                        profile = uiState.profile,
                        avatarConfig = uiState.avatarConfig,
                        posts = uiState.posts,
                        onAddPost = { viewModel.showPostCreator() },
                        onEditProfile = { viewModel.showAvatarBuilder() }
                    )
                    CoreTab.CUSTOMISE -> CustomiseTab(
                        currentTheme = uiState.currentTheme,
                        onThemeChanged = { viewModel.onThemeChanged(it) }
                    )
                    CoreTab.SETTINGS -> SettingsTab(
                        profile = uiState.profile,
                        onEditProfile = { viewModel.showAvatarBuilder() },
                        onLogout = { showLogoutDialog = true }
                    )
                }
            }
        }

        // Overlays
        if (showLogoutDialog) {
            LogoutDialog(
                username = uiState.profile.displayName.ifBlank { "Explorer" },
                onConfirm = {
                    showLogoutDialog = false
                    viewModel.logout()
                    onLogout()
                },
                onDismiss = { showLogoutDialog = false }
            )
        }

        AnimatedVisibility(
            visible = uiState.showAvatarBuilder,
            enter = scaleIn(initialScale = 0.3f, animationSpec = tween(500)) + fadeIn(),
            exit = scaleOut(targetScale = 0.3f) + fadeOut()
        ) {
            AvatarBuilderScreen(
                existingConfig = uiState.avatarConfig,
                onSave = { config ->
                    viewModel.saveAvatarConfig(config)
                },
                onBack = { viewModel.hideAvatarBuilder() }
            )
        }
    }
}
