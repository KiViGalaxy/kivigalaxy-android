package com.kivi.kivigalaxyapp.ui.profile.social

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.data.repository.ProfileRepository
import com.kivi.kivigalaxyapp.data.repository.FollowRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FollowListUiState(
    val users: List<PublicGalaxy> = emptyList(),
    val searchQuery: String = "",
    val currentMode: FollowListMode = FollowListMode.FOLLOWERS,
    val currentUserId: String = "",
    val isOwnProfile: Boolean = false,
    val followingIds: Set<String> = emptySet(),
    val mutualIds: Set<String> = emptySet(),
    val isLoading: Boolean = false
) {
    val filteredUsers: List<PublicGalaxy>
        get() = if (searchQuery.isBlank()) users
        else users.filter { 
            it.ownerName.contains(searchQuery, ignoreCase = true) || 
            it.galaxyName.contains(searchQuery, ignoreCase = true) 
        }
}

@HiltViewModel
class FollowListViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val followRepository: FollowRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FollowListUiState())
    val uiState: StateFlow<FollowListUiState> = _uiState.asStateFlow()

    fun load(userId: String, mode: FollowListMode) {
        _uiState.update { it.copy(currentUserId = userId, currentMode = mode, isLoading = true) }
        
        viewModelScope.launch {
            // Check if own profile
            profileRepository.observeOwnProfile().firstOrNull()?.let { own ->
                _uiState.update { it.copy(isOwnProfile = own.userId == userId) }
            }

            // In a real app, followRepository would have these methods
            // For now we'll simulate or use what's available
            val userList = if (mode == FollowListMode.FOLLOWERS) {
                // Fetch followers
                emptyList<PublicGalaxy>() 
            } else {
                // Fetch following
                emptyList<PublicGalaxy>()
            }
            
            _uiState.update { it.copy(users = userList, isLoading = false) }
        }
    }

    fun search(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun switchMode(mode: FollowListMode) {
        _uiState.update { it.copy(currentMode = mode) }
        load(_uiState.value.currentUserId, mode)
    }

    fun follow(userId: String) {
        viewModelScope.launch {
            if (_uiState.value.followingIds.contains(userId)) {
                profileRepository.unfollowUser(userId)
                _uiState.update { it.copy(followingIds = it.followingIds - userId) }
            } else {
                profileRepository.followUser(userId)
                _uiState.update { it.copy(followingIds = it.followingIds + userId) }
            }
        }
    }

    fun removeFollower(followerId: String) {
        viewModelScope.launch {
            profileRepository.removeFollower(followerId)
            _uiState.update { it.copy(users = it.users.filter { u -> u.userId != followerId }) }
        }
    }
}
