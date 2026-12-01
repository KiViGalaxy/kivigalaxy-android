package com.kivi.kivigalaxyapp.ui.explore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.GalaxyElement
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.data.repository.ExploreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VisitGalaxyViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val exploreRepository: ExploreRepository,
    private val auth: FirebaseAuth,
    private val firestore: com.google.firebase.firestore.FirebaseFirestore
) : ViewModel() {

    private val _targetUserId = MutableStateFlow<String?>(savedStateHandle["userId"])
    private val myUserId: String get() = auth.currentUser?.uid ?: ""

    private val _uiState = MutableStateFlow(VisitGalaxyUiState())
    val uiState = _uiState.asStateFlow()

    private var observeJob: Job? = null
    private var elementsListener: com.google.firebase.firestore.ListenerRegistration? = null

    init {
        _targetUserId.value?.let { userId ->
            startLoading(userId)
        }
    }

    fun setUserId(userId: String) {
        if (_targetUserId.value != userId) {
            _targetUserId.value = userId
            startLoading(userId)
        }
    }

    private fun startLoading(userId: String) {
        _uiState.update { it.copy(isLoading = true, galaxy = null, elements = emptyList()) }
        
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            exploreRepository.observePublicGalaxy(userId).collect { galaxy ->
                _uiState.update { it.copy(galaxy = galaxy) }
            }
        }

        elementsListener?.remove()
        elementsListener = firestore.collection("galaxies")
            .document(userId)
            .collection("elements")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val elements = snapshot.toObjects(GalaxyElement::class.java)
                    _uiState.update { it.copy(elements = elements, isLoading = false) }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
            
        viewModelScope.launch {
            exploreRepository.recordVisit(userId)
        }
    }

    fun dropReaction(emoji: String) {
        val targetId = _targetUserId.value ?: return
        viewModelScope.launch {
            exploreRepository.dropReaction(targetId, myUserId, emoji)
        }
    }

    override fun onCleared() {
        super.onCleared()
        elementsListener?.remove()
    }
}

data class VisitGalaxyUiState(
    val galaxy: PublicGalaxy? = null,
    val elements: List<GalaxyElement> = emptyList(),
    val isLoading: Boolean = true
)
