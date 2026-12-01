package com.kivi.kivigalaxyapp.ui.nebula.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.data.repository.ExploreRepository
import com.kivi.kivigalaxyapp.ui.nebula.data.NebulaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateGroupUiState(
    val searchQuery: String = "",
    val availableUsers: List<PublicGalaxy> = emptyList(),
    val selectedUserIds: Set<String> = emptySet(),
    val groupName: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CreateGroupViewModel @Inject constructor(
    private val nebulaRepo: NebulaRepository,
    private val exploreRepo: ExploreRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateGroupUiState())
    val uiState: StateFlow<CreateGroupUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    private fun loadUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Fetch trending galaxies as potential group members
                val users = exploreRepo.getTrendingGalaxies(20)
                    .filter { it.userId != auth.currentUser?.uid }
                _uiState.update { it.copy(availableUsers = users, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to load explorers", isLoading = false) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleUserSelection(userId: String) {
        _uiState.update { state ->
            val newSelection = if (state.selectedUserIds.contains(userId)) {
                state.selectedUserIds - userId
            } else {
                state.selectedUserIds + userId
            }
            state.copy(selectedUserIds = newSelection)
        }
    }

    fun onGroupNameChange(name: String) {
        _uiState.update { it.copy(groupName = name) }
    }

    fun createGroup(onSuccess: (String) -> Unit) {
        val state = _uiState.value
        if (state.groupName.isBlank() || state.selectedUserIds.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val convId = nebulaRepo.createGroupConversation(
                    name = state.groupName,
                    avatarUrl = null, // Can add avatar upload later
                    memberIds = state.selectedUserIds.toList()
                )
                
                if (convId != null) {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess(convId)
                } else {
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = "Failed to establish cluster connection. Please try again."
                        ) 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "An unexpected error occurred", isLoading = false) }
            }
        }
    }
}
