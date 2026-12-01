package com.kivi.kivigalaxyapp.ui.profile.edit

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kivi.kivigalaxyapp.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val repository: ProfileRepository,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private var usernameCheckJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observeOwnProfile().collect { profile ->
                _uiState.update { 
                    it.copy(
                        profile = profile,
                        displayName = profile.displayName,
                        username = profile.username,
                        galaxyName = profile.galaxyName,
                        bio = profile.bio,
                        website = profile.website,
                        interests = profile.interests,
                        socialLinks = profile.socialLinks,
                        moodEmoji = profile.moodEmoji,
                        vibe = profile.vibe
                    )
                }
            }
        }
    }

    fun updateField(field: EditField, value: String) {
        _uiState.update { 
            val newState = when (field) {
                EditField.DISPLAY_NAME -> it.copy(displayName = value)
                EditField.USERNAME -> it.copy(username = value.lowercase().filter { c -> c.isLetterOrDigit() || c == '_' })
                EditField.GALAXY_NAME -> it.copy(galaxyName = value)
                EditField.BIO -> it.copy(bio = value)
                EditField.WEBSITE -> it.copy(website = value)
            }
            newState.copy(hasChanges = true)
        }

        if (field == EditField.USERNAME) {
            checkUsernameAvailability(value)
        }
    }

    private fun checkUsernameAvailability(username: String) {
        usernameCheckJob?.cancel()
        if (username == _uiState.value.profile.username) {
            _uiState.update { it.copy(usernameStatus = UsernameStatus.IDLE) }
            return
        }
        if (username.length < 3) {
            _uiState.update { it.copy(usernameStatus = UsernameStatus.INVALID) }
            return
        }

        usernameCheckJob = viewModelScope.launch {
            _uiState.update { it.copy(usernameStatus = UsernameStatus.CHECKING) }
            delay(500) // Debounce
            val isAvailable = repository.isUsernameAvailable(username)
            _uiState.update { 
                it.copy(usernameStatus = if (isAvailable) UsernameStatus.AVAILABLE else UsernameStatus.TAKEN)
            }
        }
    }

    fun onPhotoSelected(uri: Uri) {
        _uiState.update { it.copy(selectedImageUri = uri, showCropScreen = true) }
    }

    fun onCropCancelled() {
        _uiState.update { it.copy(selectedImageUri = null, showCropScreen = false) }
    }

    fun onCropConfirmed(bitmap: Bitmap) {
        _uiState.update { it.copy(showCropScreen = false, isUploadingPhoto = true) }
        
        viewModelScope.launch {
            try {
                // Convert bitmap to Uri for repository
                val file = File(context.cacheDir, "cropped_profile_${System.currentTimeMillis()}.jpg")
                val out = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                out.flush()
                out.close()
                
                repository.uploadProfilePhoto(Uri.fromFile(file))
                _uiState.update { it.copy(selectedImageUri = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isUploadingPhoto = false) }
            }
        }
    }

    fun toggleInterest(interest: String) {
        _uiState.update { state ->
            val newInterests = if (state.interests.contains(interest)) {
                state.interests - interest
            } else {
                state.interests + interest
            }
            state.copy(interests = newInterests, hasChanges = true)
        }
    }

    fun updateMood(emoji: String) {
        _uiState.update { it.copy(moodEmoji = emoji, hasChanges = true) }
    }

    fun updateVibe(vibe: String) {
        _uiState.update { it.copy(vibe = vibe, hasChanges = true) }
    }

    fun updateSocialLink(platform: String, url: String) {
        _uiState.update { state ->
            val newLinks = state.socialLinks.toMutableMap()
            if (url.isBlank()) newLinks.remove(platform)
            else newLinks[platform] = url
            state.copy(socialLinks = newLinks, hasChanges = true)
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        if (!state.hasChanges || state.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to state.displayName,
                    "galaxyName" to state.galaxyName,
                    "bio" to state.bio,
                    "website" to state.website,
                    "interests" to state.interests,
                    "socialLinks" to state.socialLinks,
                    "moodEmoji" to state.moodEmoji,
                    "vibe" to state.vibe
                )

                if (state.username != state.profile.username && state.usernameStatus == UsernameStatus.AVAILABLE) {
                    repository.updateUsername(state.username, state.profile.username)
                }

                repository.updateProfile(updates)
                _uiState.update { it.copy(hasChanges = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }
}
