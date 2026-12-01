package com.kivi.kivigalaxyapp.ui.profile.settings

import com.kivi.kivigalaxyapp.data.model.WhoCanMessage

data class SettingsUiState(
    val isPublic: Boolean = true,
    val whoCanMessage: WhoCanMessage = WhoCanMessage.MUTUAL,
    val showOnlineStatus: Boolean = true,
    val showReadReceipts: Boolean = true,
    
    val notifyReactions: Boolean = true,
    val notifyFollows: Boolean = true,
    val notifyMessages: Boolean = true,
    val notifyComments: Boolean = true,
    val notifyReposts: Boolean = true,
    
    val animationIntensity: Float = 1.0f,
    val cacheSize: String = "124 MB",
    val isLoading: Boolean = false,
    val error: String? = null,

    // Dialog/Sheet management
    val activeDialog: SettingsDialog? = null
)

enum class SettingsDialog {
    CHANGE_EMAIL,
    CHANGE_PASSWORD,
    PHONE_NUMBER,
    CONNECTED_ACCOUNTS,
    WHO_CAN_MESSAGE,
    BLOCKED_GALAXIES,
    GALAXY_THEME,
    LANGUAGE,
    ARCHIVE,
    CONFIRM_DELETE
}

enum class NotifyType { REACTIONS, FOLLOWS, MESSAGES, COMMENTS, REPOSTS }
