package com.kivi.kivigalaxyapp.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.data.repository.ExploreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val exploreRepository: ExploreRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadCurrentUserVibe()
        // Default is MY_GALAXY now, so we don't load trending immediately
    }

    private fun loadCurrentUserVibe() {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch
            val vibe = exploreRepository.getCurrentUserVibe(userId)
            _uiState.update { it.copy(currentUserVibe = vibe) }
        }
    }

    fun switchTab(tab: ExploreTab) {
        _uiState.update { it.copy(activeTab = tab, galaxies = emptyList(), isLoading = tab != ExploreTab.MY_GALAXY) }
        when (tab) {
            ExploreTab.MY_GALAXY -> { /* Handled by GalaxyHomeScreen showing GalaxyCanvas */ }
            ExploreTab.TRENDING -> loadTrending()
            ExploreTab.NEARBY -> loadNearby()
            ExploreTab.SIMILAR_VIBE -> loadSimilarVibe()
        }
    }

    private fun loadTrending() {
        viewModelScope.launch {
            try {
                val galaxies = exploreRepository.getTrendingGalaxies(limit = 12)
                _uiState.update { it.copy(galaxies = galaxies, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    private fun loadNearby() {
        viewModelScope.launch {
            try {
                val location = exploreRepository.getLastKnownLocation()
                if (location == null) {
                    _uiState.update { it.copy(isLoading = false, hasLocationPermission = false) }
                    return@launch
                }
                val galaxies = exploreRepository.getNearbyGalaxies(
                    lat = location.first,
                    lng = location.second,
                    radiusKm = 50.0
                )
                _uiState.update { it.copy(galaxies = galaxies, isLoading = false, hasLocationPermission = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    private fun loadSimilarVibe() {
        viewModelScope.launch {
            try {
                val vibe = _uiState.value.currentUserVibe
                val galaxies = exploreRepository.getGalaxiesByVibe(vibe, limit = 12)
                _uiState.update { it.copy(galaxies = galaxies, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun onGalaxySelected(galaxy: PublicGalaxy) {
        _uiState.update { it.copy(selectedGalaxy = galaxy, showDetailSheet = true) }
    }

    fun dismissDetail() {
        _uiState.update { it.copy(showDetailSheet = false, selectedGalaxy = null) }
    }

    fun enterVisitMode(galaxy: PublicGalaxy) {
        viewModelScope.launch {
            exploreRepository.recordVisit(galaxy.userId)
            _uiState.update {
                it.copy(
                    showDetailSheet = false,
                    isVisiting = true,
                    visitingGalaxy = galaxy
                )
            }
        }
    }

    fun exitVisitMode() {
        _uiState.update { it.copy(isVisiting = false, visitingGalaxy = null) }
    }
}
