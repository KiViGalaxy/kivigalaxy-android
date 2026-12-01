package com.kivi.kivigalaxyapp.ui.profile.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kivi.kivigalaxyapp.data.model.WhoCanMessage
import com.kivi.kivigalaxyapp.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeOwnProfile().collect { profile ->
                _uiState.update { 
                    it.copy(
                        isPublic = profile.isPublic,
                        whoCanMessage = profile.whoCanMessage,
                        showOnlineStatus = profile.showOnlineStatus,
                        showReadReceipts = profile.showReadReceipts,
                        notifyReactions = profile.notifyReactions,
                        notifyFollows = profile.notifyFollows,
                        notifyMessages = profile.notifyMessages,
                        notifyComments = profile.notifyComments,
                        notifyReposts = profile.notifyReposts,
                        animationIntensity = profile.animationIntensity
                    )
                }
            }
        }
    }

    fun togglePublic(value: Boolean) {
        updateProfileField("isPublic", value)
    }

    fun toggleOnlineStatus(value: Boolean) {
        updateProfileField("showOnlineStatus", value)
    }

    fun toggleReadReceipts(value: Boolean) {
        updateProfileField("showReadReceipts", value)
    }

    fun toggleNotify(type: NotifyType, value: Boolean) {
        val field = when (type) {
            NotifyType.REACTIONS -> "notifyReactions"
            NotifyType.FOLLOWS -> "notifyFollows"
            NotifyType.MESSAGES -> "notifyMessages"
            NotifyType.COMMENTS -> "notifyComments"
            NotifyType.REPOSTS -> "notifyReposts"
        }
        updateProfileField(field, value)
    }

    fun cycleAnimationIntensity() {
        val current = _uiState.value.animationIntensity
        val next = when (current) {
            1.0f -> 0.5f
            0.5f -> 0.0f
            else -> 1.0f
        }
        updateProfileField("animationIntensity", next)
    }

    private fun updateProfileField(field: String, value: Any) {
        viewModelScope.launch {
            try {
                repository.updateProfile(mapOf(field to value))
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun clearCache() {
        // Implementation for clearing cache
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            kotlinx.coroutines.delay(1000) // Simulate clearing
            _uiState.update { it.copy(cacheSize = "0 MB", isLoading = false) }
        }
    }

    fun showDialog(dialog: SettingsDialog) {
        _uiState.update { it.copy(activeDialog = dialog) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(activeDialog = null) }
    }

    fun updateWhoCanMessage(option: WhoCanMessage) {
        updateProfileField("whoCanMessage", option)
        dismissDialog()
    }

    // Nav-only or future implementation methods
    fun openChangeEmail() = showDialog(SettingsDialog.CHANGE_EMAIL)
    fun openChangePassword() = showDialog(SettingsDialog.CHANGE_PASSWORD)
    fun openPhone() = showDialog(SettingsDialog.PHONE_NUMBER)
    fun openConnected() = showDialog(SettingsDialog.CONNECTED_ACCOUNTS)
    fun openWhoCanMessage() = showDialog(SettingsDialog.WHO_CAN_MESSAGE)
    fun openBlocked() = showDialog(SettingsDialog.BLOCKED_GALAXIES)
    fun openTheme() = showDialog(SettingsDialog.GALAXY_THEME)
    fun openLanguage() = showDialog(SettingsDialog.LANGUAGE)
    fun openArchive() = showDialog(SettingsDialog.ARCHIVE)
    fun confirmDeleteAccount() = showDialog(SettingsDialog.CONFIRM_DELETE)
}
