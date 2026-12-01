package com.kivi.kivigalaxyapp.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.feed.MediaViewerScreen
import com.kivi.kivigalaxyapp.ui.feed.components.CommentSheet
import com.kivi.kivigalaxyapp.ui.feed.components.PostPlanetCard
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.profile.components.ProfileHeader
import com.kivi.kivigalaxyapp.ui.theme.*

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun GalaxyProfileScreen(
    userId   : String,
    viewModel: GalaxyProfileViewModel = hiltViewModel(),
    onBack   : () -> Unit,
    onMessage: (String) -> Unit,
    onNavigateToProfile: (String) -> Unit = {},
    onEditProfile: () -> Unit = {},
    onCustomizeAvatar: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isCurrentUser = viewModel.currentUserId == userId
    val context = LocalContext.current
    var selectedMediaUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(userId) {
        viewModel.loadProfile(userId)
    }

    SharedTransitionLayout {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            // Main Content Area wrapped in an AnimatedVisibility for scope
            AnimatedVisibility(visible = true) {
                val animatedVisibilityScope = this

                Box(Modifier.fillMaxSize()) {
                    HyperSpaceBackground(intensity = 0.4f)

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        item {
                            ProfileHeader(
                                profile = uiState.profile,
                                isCurrentUser = isCurrentUser,
                                onEditProfile = onEditProfile,
                                onCustomizeAvatar = onCustomizeAvatar,
                                onFollow = { viewModel.toggleFollow(userId) },
                                onMessage = { onMessage(userId) }
                            )
                        }

                        item {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ProfileTab.entries.forEach { tab ->
                                    val isSelected = uiState.selectedTab == tab
                                    val tabLabel = when(tab) {
                                        ProfileTab.PLANETS -> "Transmissions"
                                        ProfileTab.NEBULAE -> "Nebulae"
                                        ProfileTab.TAGGED  -> "Tagged"
                                    }

                                    Box(modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .drawBehind {
                                            if (isSelected) drawRoundRect(NebulaPurple.copy(0.4f), cornerRadius = CornerRadius(20.dp.toPx()))
                                            else drawRoundRect(Color(0x11FFFFFF), cornerRadius = CornerRadius(20.dp.toPx()))
                                        }
                                        .clickable { viewModel.selectTab(tab) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text(tabLabel, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) PurpleGlow else StarGray)
                                    }
                                }
                            }
                        }

                        val postsToShow = when (uiState.selectedTab) {
                            ProfileTab.PLANETS -> uiState.posts
                            ProfileTab.NEBULAE -> uiState.mediaItems
                            ProfileTab.TAGGED -> uiState.taggedPosts
                        }

                        items(postsToShow, key = { it.id }) { post ->
                            PostPlanetCard(
                                post          = post,
                                currentUserId = viewModel.currentUserId,
                                myReaction    = uiState.myReactions[post.id],
                                onReact       = { emoji -> viewModel.react(post.id, emoji) },
                                onComment     = { viewModel.openComments(post) },
                                onRepost      = { viewModel.openRepost(post) },
                                onShare       = { viewModel.sharePost(context, post) },
                                onMore        = { /* Show post options */ },
                                onAuthorTap   = { onNavigateToProfile(post.authorId) },
                                onImageTap    = { url -> selectedMediaUrl = url },
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = animatedVisibilityScope,
                                modifier      = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // High-Fidelity Media Viewer Overlay
            AnimatedContent(
                targetState = selectedMediaUrl,
                transitionSpec = { fadeIn() togetherWith fadeOut() }
            ) { url ->
                if (url != null) {
                    BackHandler { selectedMediaUrl = null }
                    MediaViewerScreen(
                        url = url,
                        postId = "",
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@AnimatedContent,
                        onBack = { selectedMediaUrl = null }
                    )
                }
            }

            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(top = 8.dp, start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.clip(androidx.compose.foundation.shape.CircleShape).background(Color.Black.copy(alpha = 0.4f))) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = StarWhite)
                }
            }
        }

        // Modal Overlays (Comments/Reposts) handled outside transition layout for focus
        if (uiState.showComments && uiState.selectedPost != null) {
            CommentSheet(
                post = uiState.selectedPost!!,
                comments = uiState.comments,
                currentUserId = viewModel.currentUserId,
                onPostComment = { text, parentId -> viewModel.postComment(text, parentId) },
                onDismiss = { viewModel.closeComments() }
            )
        }
    }
}