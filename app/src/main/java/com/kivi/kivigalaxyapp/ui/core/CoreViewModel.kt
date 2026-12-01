package com.kivi.kivigalaxyapp.ui.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.GalaxyTheme
import com.kivi.kivigalaxyapp.data.model.UserProfile
import com.kivi.kivigalaxyapp.data.repository.AvatarRepository
import com.kivi.kivigalaxyapp.data.repository.CosmicPostRepository
import com.kivi.kivigalaxyapp.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CoreUiState(
    val profile: UserProfile = UserProfile(),
    val avatarConfig: AvatarConfig = AvatarConfig(),
    val posts: List<CosmicPost> = emptyList(),
    val currentTheme: GalaxyTheme = GalaxyTheme(),
    val isLoading: Boolean = true,
    val selectedTab: CoreTab = CoreTab.PROFILE,
    val showPostCreator: Boolean = false,
    val showAvatarBuilder: Boolean = false,
    val selectedPost: CosmicPost? = null
)

enum class CoreTab { PROFILE, CUSTOMISE, SETTINGS }

@HiltViewModel
class CoreViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val avatarRepository: AvatarRepository,
    private val postRepository: CosmicPostRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(CoreUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProfile()
        loadPosts()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch
            profileRepository.observeProfile(userId).collect { profile ->
                _uiState.update { it.copy(profile = profile, isLoading = false) }
                profile.avatarConfigId?.let { configId ->
                    val config = avatarRepository.getConfig(configId)
                    if (config != null) {
                        _uiState.update { it.copy(avatarConfig = config) }
                    }
                }
            }
        }
    }

    private fun loadPosts() {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch
            postRepository.observeUserPosts(userId).collect { posts ->
                _uiState.update { it.copy(posts = posts) }
            }
        }
    }

    fun onTabSelected(tab: CoreTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onThemeChanged(theme: GalaxyTheme) {
        _uiState.update { it.copy(currentTheme = theme) }
        viewModelScope.launch {
            profileRepository.saveTheme(auth.currentUser?.uid ?: return@launch, theme)
        }
    }

    fun createPost(post: CosmicPost) {
        viewModelScope.launch {
            postRepository.createPost(post)
            profileRepository.addEnergy(auth.currentUser?.uid ?: return@launch, 10)
        }
    }

    fun saveAvatarConfig(config: AvatarConfig) {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch
            avatarRepository.saveConfig(userId, config)
            _uiState.update { it.copy(avatarConfig = config, showAvatarBuilder = false) }
        }
    }

    fun onPostSelected(post: CosmicPost) {
        _uiState.update { it.copy(selectedPost = post) }
    }

    fun showAvatarBuilder() { _uiState.update { it.copy(showAvatarBuilder = true) } }
    fun hideAvatarBuilder() { _uiState.update { it.copy(showAvatarBuilder = false) } }
    fun showPostCreator() { _uiState.update { it.copy(showPostCreator = true) } }
    fun hidePostCreator() { _uiState.update { it.copy(showPostCreator = false) } }

    fun logout() {
        auth.signOut()
    }
}
