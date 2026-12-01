package com.kivi.kivigalaxyapp.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.repository.CosmicPostRepository
import com.kivi.kivigalaxyapp.data.repository.ReactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CosmicFeedViewModel @Inject constructor(
    private val cosmicPostRepo: CosmicPostRepository,
    private val reactionRepo: ReactionRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    val currentUserId: String = auth.currentUser?.uid ?: ""

    val posts: StateFlow<List<CosmicPost>> = cosmicPostRepo
        .observeGlobalFeed()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun reactToPost(post: CosmicPost, emoji: String) {
        viewModelScope.launch {
            reactionRepo.reactToPost(post.id, emoji)
        }
    }

    fun repost(post: CosmicPost) {
        viewModelScope.launch {
            cosmicPostRepo.repost(post)
        }
    }

    fun quoteRepost(post: CosmicPost, quoteText: String) {
        viewModelScope.launch {
            cosmicPostRepo.repost(post, quoteText)
        }
    }
}
