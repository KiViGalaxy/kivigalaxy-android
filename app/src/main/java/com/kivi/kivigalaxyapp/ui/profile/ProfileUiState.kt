package com.kivi.kivigalaxyapp.ui.profile

import com.kivi.kivigalaxyapp.data.model.UserProfile
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.FollowStatus
import com.kivi.kivigalaxyapp.data.model.PostComment
import com.kivi.kivigalaxyapp.data.model.PostReaction

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val posts: List<CosmicPost> = emptyList(),
    val mediaItems: List<CosmicPost> = emptyList(), // Nebulae/Media
    val taggedPosts: List<CosmicPost> = emptyList(),
    val followStatus: FollowStatus = FollowStatus.NONE,
    val selectedTab: ProfileTab = ProfileTab.PLANETS,
    val isLoading: Boolean = true,
    val showComments: Boolean = false,
    val showRepostDialog: Boolean = false,
    val selectedPost: CosmicPost? = null,
    val comments: List<PostComment> = emptyList(),
    val myReactions: Map<String, PostReaction> = emptyMap()
)

enum class ProfileTab { PLANETS, NEBULAE, TAGGED }
