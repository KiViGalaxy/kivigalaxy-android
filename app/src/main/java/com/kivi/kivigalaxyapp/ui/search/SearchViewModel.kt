package com.kivi.kivigalaxyapp.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {

    data class SearchUiState(
        val query: String = "",
        val selectedVibe: String? = null,
        val results: List<PublicGalaxy> = emptyList(),
        val suggestedGalaxies: List<PublicGalaxy> = emptyList(),
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    private val searchQuery = MutableStateFlow("")

    init {
        loadSuggested()
        viewModelScope.launch {
            searchQuery
                .debounce(350)
                .filter { it.length >= 2 || it.isEmpty() }
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isEmpty()) {
                        _uiState.update { it.copy(results = emptyList(), isLoading = false) }
                    } else {
                        performSearch(query)
                    }
                }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        searchQuery.value = query
    }

    fun onVibeFilterChange(vibe: String?) {
        _uiState.update { it.copy(selectedVibe = vibe) }
        if (_uiState.value.query.length >= 2) performSearch(_uiState.value.query)
        else loadSuggested()
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val results = searchRepository.searchGalaxies(
                query = query,
                vibeFilter = _uiState.value.selectedVibe
            )
            _uiState.update { it.copy(results = results, isLoading = false) }
        }
    }

    private fun loadSuggested() {
        viewModelScope.launch {
            val suggested = searchRepository.getSuggestedGalaxies()
            _uiState.update { it.copy(suggestedGalaxies = suggested) }
        }
    }
}
