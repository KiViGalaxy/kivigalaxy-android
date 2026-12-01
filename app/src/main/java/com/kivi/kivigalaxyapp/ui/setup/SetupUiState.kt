package com.kivi.kivigalaxyapp.ui.setup

import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy

data class SetupUiState(
    val currentStep          : Int                = 0,
    val displayName          : String             = "",
    val username             : String             = "",
    val usernameSuggestions  : List<String>       = emptyList(),
    val galaxyName           : String             = "",
    val bio                  : String             = "",
    val moodEmoji            : String             = "🌌",
    val photoUrl             : String?            = null,
    val bannerUrl            : String?            = null,
    val avatarConfig         : AvatarConfig?      = null,
    val showAvatarBuilder    : Boolean            = false,
    val selectedInterests    : Set<String>        = emptySet(),
    val selectedVibe         : String             = "Futuristic",
    val suggestedUsers       : List<PublicGalaxy> = emptyList(),
    val followedDuringSetup  : Set<String>        = emptySet(),
    val usernameStatus       : UsernameStatus     = UsernameStatus.IDLE,
    val usernameError        : String?            = null,
    val setupComplete        : Boolean            = false,
    val isLoading            : Boolean            = false,
    val errorMessage         : String?            = null
)

enum class UsernameStatus { IDLE, CHECKING, AVAILABLE, TAKEN }
