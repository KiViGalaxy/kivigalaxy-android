package com.kivi.kivigalaxyapp.ui.profile

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.MediaType
import com.kivi.kivigalaxyapp.data.repository.ProfileRepository
import com.kivi.kivigalaxyapp.data.repository.CosmicPostRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Premium Own Profile ViewModel.
 * Standard: Meta-standard architecture with reactive data streams.
 */
@HiltViewModel
class OwnProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val cosmicPostRepository: CosmicPostRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val me: String = auth.currentUser?.uid ?: ""

    init {
        if (me.isNotEmpty()) {
            loadData()
        }
    }

    private fun loadData() {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            // Observe profile changes
            profileRepository.observeOwnProfile()
                .onEach { profile ->
                    _uiState.update { it.copy(profile = profile) }
                }
                .launchIn(viewModelScope)

            // Observe user posts and categorize them for the premium grid
            cosmicPostRepository.observeUserPosts(me)
                .onEach { allPosts ->
                    _uiState.update { state ->
                        state.copy(
                            posts = allPosts.filter {
                                it.mediaType == MediaType.TEXT || it.mediaType == MediaType.NONE
                            },
                            mediaItems = allPosts.filter {
                                it.mediaType == MediaType.IMAGE ||
                                it.mediaType == MediaType.VIDEO ||
                                it.mediaType == MediaType.MULTI
                            },
                            taggedPosts = emptyList(), // Future Phase
                            isLoading = false
                        )
                    }
                }
                .launchIn(viewModelScope)

            // Observe my reactions for these posts
            cosmicPostRepository.observeUserReactions(me)
                .onEach { reactions ->
                    _uiState.update { it.copy(myReactions = reactions) }
                }
                .launchIn(viewModelScope)
        }
    }

    fun selectTab(tab: ProfileTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun react(postId: String, emoji: String) {
        viewModelScope.launch {
            cosmicPostRepository.toggleReaction(
                postId = postId,
                userId = me,
                emoji = emoji)
        }
    }

    fun openComments(post: CosmicPost) {
        _uiState.update { it.copy(showComments = true, selectedPost = post) }
        loadComments(post.id)
    }

    fun closeComments() {
        _uiState.update { it.copy(showComments = false, selectedPost = null, comments = emptyList()) }
    }

    private fun loadComments(postId: String) {
        viewModelScope.launch {
            cosmicPostRepository.observeComments(postId)
                .onEach { comments ->
                    _uiState.update { it.copy(comments = comments) }
                }
                .launchIn(viewModelScope)
        }
    }

    fun postComment(text: String, parentId: String?) {
        val postId = _uiState.value.selectedPost?.id ?: return
        viewModelScope.launch {
            cosmicPostRepository.addComment(
                postId = postId,
                text = text,
                parentId = parentId
            )
        }
    }

    fun openRepost(post: CosmicPost) {
        _uiState.update { it.copy(showRepostDialog = true, selectedPost = post) }
    }

    fun sharePost(context: Context, post: CosmicPost) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "Check out this cosmic transmission: ${post.text}")
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share Transmission")
        context.startActivity(shareIntent)
    }
}
