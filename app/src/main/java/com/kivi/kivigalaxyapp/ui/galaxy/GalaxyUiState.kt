package com.kivi.kivigalaxyapp.ui.galaxy

import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.ElementType
import com.kivi.kivigalaxyapp.data.model.GalaxyElement
import com.kivi.kivigalaxyapp.data.model.PostComment

data class GalaxyUiState(
    val galaxyName: String = "",
    val ownerName: String = "",
    val ownerAvatarUrl: String? = null,
    val useAvatar: Boolean = false,
    val avatarConfigId: String? = null,
    val energyPoints: Int = 0,
    val maxEnergy: Int = 1000,
    val elements: List<GalaxyElement> = emptyList(),
    val isLoading: Boolean = true,
    
    // UI Sheets visibility
    val showAddSheet: Boolean = false,
    val showPostCreator: Boolean = false,
    val showStoryCreator: Boolean = false,
    val showLaunchSheet: Boolean = false,
    val pendingElementType: ElementType? = null,
    val selectedElement: GalaxyElement? = null,
    
    // Social interactions
    val activePulse: CosmicPost? = null,
    val activePulseList: List<CosmicPost> = emptyList(),
    val activePulseIndex: Int = -1,
    
    val activeCommentsPost: CosmicPost? = null,
    val activeCommentsList: List<PostComment> = emptyList(),
    val activeRepostPost: CosmicPost? = null,
    
    val galaxyVibe: String = "Futuristic",
    val isUploading: Boolean = false
)

// Energy progress 0.0–1.0
val GalaxyUiState.energyProgress: Float
    get() = if (maxEnergy > 0) energyPoints.toFloat() / maxEnergy.toFloat() else 0f

// Galaxy "size" tier based on energy
val GalaxyUiState.galaxyTier: String
    get() = when {
        energyPoints < 100 -> "Nebula"
        energyPoints < 300 -> "Dwarf Star"
        energyPoints < 600 -> "Solar"
        energyPoints < 900 -> "Giant"
        else -> "Supernova"
    }
