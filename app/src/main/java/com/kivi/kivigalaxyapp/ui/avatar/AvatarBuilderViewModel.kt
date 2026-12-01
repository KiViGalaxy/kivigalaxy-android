package com.kivi.kivigalaxyapp.ui.avatar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import com.kivi.kivigalaxyapp.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AvatarBuilderViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AvatarBuilderUiState())
    val uiState: StateFlow<AvatarBuilderUiState> = _uiState.asStateFlow()

    fun loadConfig(config: AvatarConfig) {
        _uiState.update { it.copy(config = config) }
    }

    suspend fun loadConfigById(configId: String): AvatarConfig? {
        return repository.loadAvatarConfig(configId)
    }

    fun selectCategory(category: AvatarCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun update(updater: (AvatarConfig) -> AvatarConfig) {
        _uiState.update { it.copy(config = updater(it.config)) }
    }

    fun save() {
        val config = _uiState.value.config
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                repository.saveAvatarConfig(config)
            } catch (e: Exception) {
                // Handle error
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }
}
