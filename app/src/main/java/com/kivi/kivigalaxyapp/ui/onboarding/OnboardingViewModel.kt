package com.kivi.kivigalaxyapp.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor() : ViewModel() {
    
    data class OnboardingState(
        val currentStep: Int = 0,
        val galaxyName: String = "",
        val selectedVibe: GalaxyVibe = GalaxyVibe.FUTURISTIC,
        val isNameValid: Boolean = false
    )
    
    enum class GalaxyVibe(val label: String) {
        MINIMAL("Minimal"),
        CREATIVE("Creative"),
        FUTURISTIC("Futuristic"),
        CHAOTIC("Chaotic")
    }
    
    private val _state = MutableStateFlow(OnboardingState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<OnboardingEvent>()
    val events = _events.asSharedFlow()
    
    fun onGalaxyNameChanged(name: String) {
        _state.update { it.copy(galaxyName = name, isNameValid = name.length >= 3) }
    }
    
    fun onVibeSelected(vibe: GalaxyVibe) {
        _state.update { it.copy(selectedVibe = vibe) }
    }
    
    fun onNextStep() {
        if (_state.value.currentStep < 3) {
            _state.update { it.copy(currentStep = it.currentStep + 1) }
        } else {
            onCompleteOnboarding()
        }
    }
    
    fun onPreviousStep() {
        _state.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0)) }
    }
    
    fun onCompleteOnboarding() {
        viewModelScope.launch {
            // In a real app, you'd save the galaxy name and vibe to a repository here
            _events.emit(OnboardingEvent.FinishOnboarding)
        }
    }

    sealed class OnboardingEvent {
        object FinishOnboarding : OnboardingEvent()
    }
}
