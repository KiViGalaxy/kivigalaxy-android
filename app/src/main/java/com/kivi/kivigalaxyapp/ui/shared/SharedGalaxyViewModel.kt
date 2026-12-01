package com.kivi.kivigalaxyapp.ui.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kivi.kivigalaxyapp.data.model.GalaxyElement
import com.kivi.kivigalaxyapp.data.model.SharedGalaxy
import com.kivi.kivigalaxyapp.data.repository.SharedGalaxyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SharedGalaxyViewModel @Inject constructor(
    private val repository: SharedGalaxyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SharedGalaxyUiState())
    val uiState = _uiState.asStateFlow()

    fun loadSharedGalaxy(id: String) {
        viewModelScope.launch {
            repository.observeSharedGalaxy(id).collect { galaxy ->
                _uiState.update { it.copy(galaxy = galaxy, isLoading = false) }
            }
        }
    }

    fun addElement(element: GalaxyElement) {
        val galaxyId = _uiState.value.galaxy?.id ?: return
        viewModelScope.launch {
            repository.addElementToShared(galaxyId, element)
        }
    }
}

data class SharedGalaxyUiState(
    val galaxy: SharedGalaxy? = null,
    val isLoading: Boolean = true
)
