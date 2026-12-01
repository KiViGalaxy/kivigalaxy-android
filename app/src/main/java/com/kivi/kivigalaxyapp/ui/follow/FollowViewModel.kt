package com.kivi.kivigalaxyapp.ui.follow

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kivi.kivigalaxyapp.data.model.FollowResult
import com.kivi.kivigalaxyapp.data.model.FollowStatus
import com.kivi.kivigalaxyapp.data.repository.FollowRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FollowViewModel @Inject constructor(
    private val followRepo: FollowRepository
) : ViewModel() {

    // Cache follow statuses to avoid repeated Firestore reads on scroll
    private val statusCache = mutableStateMapOf<String, FollowStatus>()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // Expose mutual follow event for merge celebration
    private val _mutualEvent = MutableSharedFlow<String>()
    val mutualEvent = _mutualEvent.asSharedFlow()

    fun observeStatus(targetId: String): StateFlow<FollowStatus> {
        val flow = MutableStateFlow(statusCache[targetId] ?: FollowStatus.NONE)
        viewModelScope.launch {
            val status = followRepo.getStatus(targetId)
            statusCache[targetId] = status
            flow.value = status
        }
        return flow.asStateFlow()
    }

    fun follow(targetId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = followRepo.follow(targetId)
                statusCache[targetId] = if (result == FollowResult.MUTUAL_FOLLOW)
                    FollowStatus.MUTUAL else FollowStatus.FOLLOWING
                if (result == FollowResult.MUTUAL_FOLLOW) {
                    _mutualEvent.emit(targetId)
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun unfollow(targetId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                followRepo.unfollow(targetId)
                statusCache[targetId] = FollowStatus.NONE
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
