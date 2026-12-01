package com.kivi.kivigalaxyapp.ui.signals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.repository.SignalRepository
import com.kivi.kivigalaxyapp.util.MockDataGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignalsViewModel @Inject constructor(
    private val signalRepository: SignalRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignalsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadSignals()
    }

    private fun loadSignals() {
        _uiState.update {
            it.copy(
                signals = MockDataGenerator.getMockSignals(),
                unreadCount = 2,
                isLoading = false,
                hasMore = true // For testing pagination UI
            )
        }
        // In the background, try to load from real firestore if logged in
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch
            if (userId.isEmpty()) return@launch
            signalRepository.observeSignals(userId).collect { signals ->
                if (signals.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            signals = signals + MockDataGenerator.getMockSignals(),
                            unreadCount = signals.count { s -> !s.isRead },
                            isLoading = false,
                            hasMore = false // Switch off pagination if real data is small
                        )
                    }
                }
            }
        }
    }

    fun loadMore() {
        if (_uiState.value.isLoading) return
        
        viewModelScope.launch {
            // Simulate a delay for "Load More" visualization
            delay(1500)
            _uiState.update { state ->
                state.copy(
                    hasMore = false // Stop loading more after one mock page
                )
            }
        }
    }

    fun markAllRead() {
        _uiState.update { state ->
            state.copy(signals = state.signals.map { it.copy(isRead = true) }, unreadCount = 0)
        }
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch
            if (userId.isNotEmpty()) signalRepository.markAllRead(userId)
        }
    }
}

data class SignalsUiState(
    val signals: List<com.kivi.kivigalaxyapp.data.model.Signal> = emptyList(),
    val isLoading: Boolean = true,
    val unreadCount: Int = 0,
    val hasMore: Boolean = false,
    val lastDocument: com.google.firebase.firestore.DocumentSnapshot? = null
)
