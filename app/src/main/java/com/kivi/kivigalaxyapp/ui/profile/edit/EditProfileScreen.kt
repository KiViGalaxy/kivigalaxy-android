package com.kivi.kivigalaxyapp.ui.profile.edit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.profile.edit.components.*
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun EditProfileScreen(
    viewModel    : EditProfileViewModel = hiltViewModel(),
    onBack       : () -> Unit,
    onAvatarBuild: () -> Unit
) {
    val uiState  by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Photo picker (Android Photo Picker)
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { viewModel.onPhotoSelected(it) } }

    if (uiState.showCropScreen && uiState.selectedImageUri != null) {
        ImageCropScreen(
            imageUri = uiState.selectedImageUri!!,
            onConfirm = { viewModel.onCropConfirmed(it) },
            onCancel = { viewModel.onCropCancelled() }
        )
    } else {
        Scaffold(
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .drawBehind { drawRect(Color(0xEE050714)) }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = onBack) {
                            Text("Cancel", color = StarWhiteSoft)
                        }

                        Text(
                            "Edit Profile",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 16.sp,
                            color      = StarWhite
                        )

                        TextButton(
                            onClick  = {
                                viewModel.saveProfile()
                                onBack()
                            },
                            enabled = uiState.hasChanges && !uiState.isSaving
                        ) {
                            if (uiState.isSaving) {
                                CircularProgressIndicator(
                                    color = CyberCyan,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    "Save",
                                    color = if (uiState.hasChanges) CyberCyan
                                        else StarGray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                HyperSpaceBackground(intensity = 0.3f)

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 60.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // ── AVATAR EDIT ──────────────────────────────────────
                    item {
                        AvatarEditSection(
                            profile      = uiState.profile,
                            isUploading  = uiState.isUploadingPhoto,
                            onPhotoTap   = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onAvatarBuild= onAvatarBuild
                        )
                    }

                    // ── SECTION: IDENTITY ────────────────────────────────
                    item { EditSectionHeader(title = "Identity", icon = "✨") }

                    item {
                        ProfileFieldRow(
                            label     = "Display Name",
                            value     = uiState.displayName,
                            onChange  = { viewModel.updateField(EditField.DISPLAY_NAME, it) },
                            icon      = "👤",
                            maxLength = 30
                        )
                    }
                    item {
                        ProfileFieldRow(
                            label     = "Username",
                            value     = uiState.username,
                            onChange  = { viewModel.updateField(EditField.USERNAME, it) },
                            icon      = "@",
                            maxLength = 24,
                            prefix    = "@",
                            trailingContent = {
                                when (uiState.usernameStatus) {
                                    UsernameStatus.CHECKING ->
                                        CircularProgressIndicator(
                                            color = CyberCyan,
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 1.5.dp
                                        )
                                    UsernameStatus.AVAILABLE ->
                                        Text("✓", color = Color(0xFF69F0AE), fontSize = 14.sp)
                                    UsernameStatus.TAKEN ->
                                        Text("✗", color = Color(0xFFFF5252), fontSize = 14.sp)
                                    else -> {}
                                }
                            }
                        )
                    }
                    item {
                        ProfileFieldRow(
                            label     = "Galaxy Name",
                            value     = uiState.galaxyName,
                            onChange  = { viewModel.updateField(EditField.GALAXY_NAME, it) },
                            icon      = "🌌",
                            maxLength = 40
                        )
                    }

                    // ── SECTION: ABOUT ───────────────────────────────────
                    item { EditSectionHeader(title = "About", icon = "📡") }

                    item {
                        BioFieldRow(
                            value    = uiState.bio,
                            onChange = { viewModel.updateField(EditField.BIO, it) }
                        )
                    }
                    item {
                        ProfileFieldRow(
                            label    = "Website",
                            value    = uiState.website,
                            onChange = { viewModel.updateField(EditField.WEBSITE, it) },
                            icon     = "🔗",
                            keyboardType = KeyboardType.Uri
                        )
                    }

                    // ── SECTION: MOOD ────────────────────────────────────
                    item { EditSectionHeader(title = "Current Mood", icon = "⭐") }
                    item {
                        MoodPickerRow(
                            currentMood = uiState.moodEmoji,
                            onMoodSelect= { viewModel.updateMood(it) }
                        )
                    }

                    // ── SECTION: INTERESTS ───────────────────────────────
                    item { EditSectionHeader(title = "What Pulls Your Gravity", icon = "🌌") }
                    item {
                        InterestEditGrid(
                            selected  = uiState.interests,
                            onToggle  = { viewModel.toggleInterest(it) }
                        )
                    }

                    // ── SECTION: SOCIAL LINKS ────────────────────────────
                    item { EditSectionHeader(title = "Portals", icon = "🌀") }
                    item {
                        SocialLinksEditor(
                            links    = uiState.socialLinks,
                            onChange = { platform, url -> viewModel.updateSocialLink(platform, url) }
                        )
                    }

                    // ── SECTION: GALAXY VIBE ─────────────────────────────
                    item { EditSectionHeader(title = "Galaxy Vibe", icon = "🎨") }
                    item {
                        VibePickerRow(
                            selected = uiState.vibe,
                            onSelect = { viewModel.updateVibe(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditSectionHeader(title: String, icon: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(icon, fontSize = 16.sp)
        Text(
            title.uppercase(),
            fontSize = 12.sp,
            color = StarGray,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodPickerRow(currentMood: String, onMoodSelect: (String) -> Unit) {
    val moods = listOf("🌌", "🚀", "🪐", "⭐", "👾", "🌠", "🛰️", "🛸")
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        moods.forEach { mood ->
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(if (currentMood == mood) CyberCyan.copy(0.2f) else Color(0x11FFFFFF))
                    .border(1.dp, if (currentMood == mood) CyberCyan else Color.Transparent, androidx.compose.foundation.shape.CircleShape)
                    .clickable { onMoodSelect(mood) },
                contentAlignment = Alignment.Center
            ) {
                Text(mood, fontSize = 20.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VibePickerRow(selected: String, onSelect: (String) -> Unit) {
    val vibes = listOf("Futuristic", "Retro-Space", "Cyber", "Dark Nebula", "Star Light")
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        vibes.forEach { vibe ->
            val isSelected = selected == vibe
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) NebulaPurple.copy(0.4f) else Color(0x11FFFFFF))
                    .border(0.5.dp, if (isSelected) PurpleGlow else Color.Transparent, RoundedCornerShape(20.dp))
                    .clickable { onSelect(vibe) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(vibe, color = if (isSelected) PurpleGlow else StarWhiteSoft, fontSize = 13.sp)
            }
        }
    }
}
