package com.kivi.kivigalaxyapp.ui.nebula.hub

import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Conversation

data class HubUiState(
    val currentUserId  : String = "",
    val conversations  : List<Conversation> = emptyList(),
    val activeNow      : List<PublicGalaxy> = emptyList(),
    val requestCount   : Int = 0,
    val searchQuery    : String = "",
    val isLoading      : Boolean = false,
    val error          : String? = null
)
