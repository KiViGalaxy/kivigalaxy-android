package com.kivi.kivigalaxyapp.ui.profile.edit

import android.net.Uri
import com.kivi.kivigalaxyapp.data.model.UserProfile

data class EditProfileUiState(
    val profile: UserProfile = UserProfile(),
    val displayName: String = "",
    val username: String = "",
    val galaxyName: String = "",
    val bio: String = "",
    val website: String = "",
    val interests: List<String> = emptyList(),
    val socialLinks: Map<String, String> = emptyMap(),
    val moodEmoji: String = "🌌",
    val vibe: String = "Futuristic",
    
    val selectedImageUri: Uri? = null,
    val showCropScreen: Boolean = false,
    
    val usernameStatus: UsernameStatus = UsernameStatus.IDLE,
    val isSaving: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val hasChanges: Boolean = false,
    val error: String? = null
)

enum class UsernameStatus { IDLE, CHECKING, AVAILABLE, TAKEN, INVALID }

enum class EditField { DISPLAY_NAME, USERNAME, GALAXY_NAME, BIO, WEBSITE }
