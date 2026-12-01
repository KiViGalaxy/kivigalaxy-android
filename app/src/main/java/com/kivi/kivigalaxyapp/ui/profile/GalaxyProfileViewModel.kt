package com.kivi.kivigalaxyapp.ui.profile

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.FollowStatus
import com.kivi.kivigalaxyapp.data.model.UserProfile
import com.kivi.kivigalaxyapp.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Premium Profile ViewModel for KiviGalaxy.
 * Handles social interactions, profile data streams, and cosmic events.
 * 
 * Standard: Meta/Instagram Quality.
 */
@HiltViewModel
class GalaxyProfileViewModel @Inject constructor(
    private val profileRepo: ProfileRepository,
    private val cosmicPostRepo: CosmicPostRepository,
    private val followRepo: FollowRepository,
    private val commentRepo: CommentRepository,
    private val reactionRepo: ReactionRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    val currentUserId: String = auth.currentUser?.uid ?: ""
    private var profileJob: Job? = null

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile(userId: String) {
        if (userId.isBlank()) return
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            combine(
                profileRepo.observeProfile(userId),
                cosmicPostRepo.observeUserPosts(userId),
                followRepo.observeFollowStatus(userId)
            ) { profile: UserProfile, allPosts: List<CosmicPost>, status: FollowStatus ->
                _uiState.update { 
                    it.copy(
                        profile = profile,
                        posts = allPosts.filter { it.mediaType == com.kivi.kivigalaxyapp.data.model.MediaType.TEXT || it.mediaType == com.kivi.kivigalaxyapp.data.model.MediaType.NONE },
                        mediaItems = allPosts.filter { it.mediaType == com.kivi.kivigalaxyapp.data.model.MediaType.IMAGE || it.mediaType == com.kivi.kivigalaxyapp.data.model.MediaType.VIDEO || it.mediaType == com.kivi.kivigalaxyapp.data.model.MediaType.MULTI },
                        followStatus = status,
                        isLoading = false
                    )
                }
            }.catch { e ->
                _uiState.update { it.copy(isLoading = false) }
            }.collect()
        }
    }

    fun toggleFollow(userId: String) {
        if (userId == currentUserId) return
        viewModelScope.launch {
            try {
                followRepo.toggleFollow(userId)
            } catch (e: Exception) {
                // In a Meta-standard app, we might show a Snackbar here
            }
        }
    }

    fun selectTab(tab: ProfileTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectTab(index: Int) {
        val tab = ProfileTab.entries.getOrElse(index) { ProfileTab.PLANETS }
        selectTab(tab)
    }

    fun openComments(post: CosmicPost) {
        _uiState.update { it.copy(showComments = true, selectedPost = post) }
        viewModelScope.launch {
            commentRepo.observeComments(post.id).collect { comments ->
                _uiState.update { it.copy(comments = comments) }
            }
        }
    }

    fun closeComments() {
        _uiState.update { it.copy(showComments = false, selectedPost = null, comments = emptyList()) }
    }

    fun openRepost(post: CosmicPost) {
        _uiState.update { it.copy(showRepostDialog = true, selectedPost = post) }
    }

    fun closeRepost() {
        _uiState.update { it.copy(showRepostDialog = false, selectedPost = null) }
    }

    fun postComment(text: String, parentId: String? = null) {
        val postId = _uiState.value.selectedPost?.id ?: return
        if (text.isBlank()) return
        
        viewModelScope.launch {
            commentRepo.postComment(postId, text, parentId)
        }
    }

    fun react(postId: String, emoji: String) {
        viewModelScope.launch {
            reactionRepo.reactToPost(postId, emoji)
        }
    }

    /**
     * Triggers a repost event.
     */
    fun repostPost(post: CosmicPost, quoteText: String? = null) {
        viewModelScope.launch {
            cosmicPostRepo.repost(post, quoteText)
            closeRepost()
        }
    }

    /**
     * Native platform sharing for Cosmic Posts.
     */
    fun sharePost(context: Context, post: CosmicPost) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Cosmic Discovery: ${post.authorName}'s Planet")
            val shareText = if (post.text.isNotEmpty()) {
                "\"${post.text}\"\n\nExplore this planet in KiviGalaxy!"
            } else {
                "Check out this discovery in KiviGalaxy!"
            }
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Cosmic Discovery"))
    }
}
