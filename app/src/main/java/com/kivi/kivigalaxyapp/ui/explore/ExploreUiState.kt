package com.kivi.kivigalaxyapp.ui.explore

import com.kivi.kivigalaxyapp.data.model.PublicGalaxy

enum class ExploreTab { MY_GALAXY, TRENDING, NEARBY, SIMILAR_VIBE }

data class ExploreUiState(
    val activeTab: ExploreTab = ExploreTab.MY_GALAXY,
    val galaxies: List<PublicGalaxy> = emptyList(),
    val isLoading: Boolean = false,
    val selectedGalaxy: PublicGalaxy? = null,
    val showDetailSheet: Boolean = false,
    val isVisiting: Boolean = false,
    val visitingGalaxy: PublicGalaxy? = null,
    val currentUserVibe: String = "Futuristic",
    val hasLocationPermission: Boolean = false,
    val errorMessage: String? = null
)
