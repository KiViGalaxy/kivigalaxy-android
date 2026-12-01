package com.kivi.kivigalaxyapp.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.ui.feed.MediaViewerScreen
import com.kivi.kivigalaxyapp.ui.feed.components.PostPlanetCard
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.profile.components.GravityInterestsSection
import com.kivi.kivigalaxyapp.ui.profile.components.ProfileHeroSection
import com.kivi.kivigalaxyapp.ui.theme.*

@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun OwnProfileScreen(
    viewModel        : OwnProfileViewModel = hiltViewModel(),
    onEditProfile    : () -> Unit,
    onSettings       : () -> Unit,
    onFollowers      : () -> Unit,
    onFollowing      : () -> Unit,
    onAvatarBuilder  : () -> Unit,
    onPostTap        : (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val context = LocalContext.current
    var selectedMediaUrl by remember { mutableStateOf<String?>(null) }

    // Parallax offset for hero section
    val firstItemOffset by remember {
        derivedStateOf { 
            if (listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset.toFloat()
            } else {
                0f
            }
        }
    }

    SharedTransitionLayout {
        Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
            HyperSpaceBackground(intensity = 0.5f)

            AnimatedVisibility(visible = true) {
                val animatedVisibilityScope = this
                
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    // ── HERO HEADER ──────────────────────────────────────────
                    item {
                        ProfileHeroSection(
                            profile       = uiState.profile,
                            parallaxOffset= firstItemOffset,
                            onEditProfile = onEditProfile,
                            onSettings    = onSettings,
                            onAvatarTap   = onAvatarBuilder,
                            onFollowers   = onFollowers,
                            onFollowing   = onFollowing
                        )
                    }

                    // ── INTERESTS / GRAVITY ──────────────────────────────────
                    if (uiState.profile.interests.isNotEmpty()) {
                        item {
                            GravityInterestsSection(
                                interests = uiState.profile.interests,
                                onEdit    = onEditProfile
                            )
                        }
                    }

                    // ── POST TABS ────────────────────────────────────────────
                    stickyHeader {
                        PostTabsBar(
                            selectedTab = uiState.selectedTab,
                            onTabSelect = { viewModel.selectTab(it) }
                        )
                    }

                    // ── POSTS CONTENT ────────────────────────────────────────
                    val postsToShow = when (uiState.selectedTab) {
                        ProfileTab.PLANETS  -> uiState.posts
                        ProfileTab.NEBULAE  -> uiState.mediaItems
                        ProfileTab.TAGGED   -> uiState.taggedPosts
                    }

                    if (postsToShow.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 80.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (uiState.selectedTab) {
                                        ProfileTab.PLANETS -> "No planets in this galaxy yet."
                                        ProfileTab.NEBULAE -> "No nebula transmissions yet."
                                        ProfileTab.TAGGED  -> "No tagged cosmic events."
                                    },
                                    color = StarGray,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        if (uiState.selectedTab == ProfileTab.PLANETS) {
                            items(postsToShow.size) { index ->
                                val post = postsToShow[index]
                                PostPlanetCard(
                                    post = post,
                                    currentUserId = uiState.profile.userId,
                                    myReaction = uiState.myReactions[post.id],
                                    onReact = { emoji -> viewModel.react(post.id, emoji) },
                                    onComment = { viewModel.openComments(post) },
                                    onRepost = { viewModel.openRepost(post) },
                                    onShare = { viewModel.sharePost(context, post) },
                                    onMore = { /* Handle more */ },
                                    onAuthorTap = { /* Already on profile */ },
                                    onImageTap = { url -> selectedMediaUrl = url },
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            item {
                                MediaGrid(
                                    posts = postsToShow,
                                    onPostTap = { id -> onPostTap(id) },
                                    onImageTap = { url -> selectedMediaUrl = url },
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = animatedVisibilityScope
                                )
                            }
                        }
                    }
                }
            }

            // High-Fidelity Media Viewer Overlay
            AnimatedContent(
                targetState = selectedMediaUrl,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "MediaViewer"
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
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MediaGrid(
    posts: List<CosmicPost>,
    onPostTap: (String) -> Unit,
    onImageTap: (String) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val columns = 3
    val rows = posts.chunked(columns)
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(1.dp)
    ) {
        rows.forEach { rowPosts ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowPosts.forEach { post ->
                    val firstMedia = post.mediaUrls.firstOrNull()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(1.dp)
                            .clickable { 
                                if (firstMedia != null) onImageTap(firstMedia)
                                else onPostTap(post.id) 
                            }
                    ) {
                        if (firstMedia != null) {
                            with(sharedTransitionScope) {
                                AsyncImage(
                                    model = firstMedia,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .sharedElement(
                                            rememberSharedContentState(key = "media_$firstMedia"),
                                            animatedVisibilityScope = animatedVisibilityScope
                                        ),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                        
                        if (post.mediaUrls.size > 1) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .background(Color.Black.copy(0.4f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("⧉", color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }
                }
                repeat(columns - rowPosts.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun PostTabsBar(
    selectedTab: ProfileTab,
    onTabSelect: (ProfileTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepSpace.copy(alpha = 0.9f))
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ProfileTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onTabSelect(tab) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = when(tab) {
                        ProfileTab.PLANETS -> "Planets"
                        ProfileTab.NEBULAE -> "Nebulae"
                        ProfileTab.TAGGED -> "Tagged"
                    },
                    color = if (isSelected) CyberCyan else StarGray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(width = 20.dp, height = 2.dp)
                            .background(CyberCyan, RoundedCornerShape(1.dp))
                    )
                }
            }
        }
    }
}
