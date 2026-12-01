package com.kivi.kivigalaxyapp.ui.galaxy

import android.Manifest
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.kivi.kivigalaxyapp.ui.explore.ExploreTab
import com.kivi.kivigalaxyapp.ui.explore.ExploreViewModel
import com.kivi.kivigalaxyapp.ui.explore.components.ExploreTabBar
import com.kivi.kivigalaxyapp.ui.explore.components.GalaxyDetailSheet
import com.kivi.kivigalaxyapp.ui.explore.components.SpaceCanvas
import com.kivi.kivigalaxyapp.ui.explore.components.VisitGalaxyScreen
import com.kivi.kivigalaxyapp.ui.feed.CosmicFeedSheet
import com.kivi.kivigalaxyapp.ui.feed.components.CommentSheet
import com.kivi.kivigalaxyapp.ui.feed.components.PulseViewerScreen
import com.kivi.kivigalaxyapp.ui.feed.components.RepostSheet
import com.kivi.kivigalaxyapp.ui.feed.components.StoryCreatorSheet
import com.kivi.kivigalaxyapp.ui.galaxy.components.*
import com.kivi.kivigalaxyapp.ui.profile.components.PostCreatorSheet
import com.kivi.kivigalaxyapp.ui.theme.*

@OptIn(ExperimentalPermissionsApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun GalaxyHomeScreen(
    viewModel: GalaxyViewModel = hiltViewModel(),
    exploreViewModel: ExploreViewModel = hiltViewModel(),
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onNavigateToSignals: () -> Unit = {},
    onNavigateToNebula: () -> Unit = {},
    onNavigateToProfile: (String) -> Unit = {},
    onNavigateToMediaViewer: (String, String) -> Unit = { _, _ -> },
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val exploreUiState by exploreViewModel.uiState.collectAsStateWithLifecycle()
    val feedItems by viewModel.feedItems.collectAsStateWithLifecycle()
    val mutualMembers by viewModel.mutualMembers.collectAsStateWithLifecycle()
    val cosmicPosts by viewModel.cosmicPosts.collectAsStateWithLifecycle()
    val pulseSignals by viewModel.pulseSignals.collectAsStateWithLifecycle()
    
    var searchQuery by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    // Feed sheet state
    val feedExpanded = remember { mutableStateOf(false) }
    val sheetOffset = remember { Animatable(1f) }

    val locationPermissionState = rememberPermissionState(
        permission = Manifest.permission.ACCESS_COARSE_LOCATION
    ) { granted ->
        if (granted) {
            exploreViewModel.switchTab(ExploreTab.NEARBY)
        }
    }

    LaunchedEffect(feedExpanded.value) {
        sheetOffset.animateTo(
            targetValue = if (feedExpanded.value) 0f else 1f,
            animationSpec = spring(Spring.DampingRatioMediumBouncy)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HyperSpaceBackground(modifier = Modifier.fillMaxSize())

        Box(modifier = Modifier.fillMaxSize()) {
            if (exploreUiState.activeTab == ExploreTab.MY_GALAXY) {
                GalaxyCanvas(
                    elements = uiState.elements,
                    feedItems = feedItems,
                    mutualMembers = mutualMembers,
                    ownerAvatarUrl = uiState.ownerAvatarUrl,
                    onElementTap = { viewModel.onElementSelected(it) },
                    onElementDrag = { id, x, y -> viewModel.onElementMoved(id, x, y) },
                    onFeedItemTap = { item -> onNavigateToProfile(item.authorId) },
                    onMutualMemberTap = { member -> onNavigateToProfile(member.userId) }
                )
            } else {
                if (exploreUiState.isLoading && exploreUiState.galaxies.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CyberCyan)
                    }
                } else {
                    SpaceCanvas(
                        galaxies = exploreUiState.galaxies,
                        onGalaxyTap = { exploreViewModel.onGalaxySelected(it) }
                    )
                }
            }
        }

        // Layer 3: Top Navigation
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        ) {
            GalaxyTopBar(
                galaxyName = uiState.galaxyName.ifEmpty { "My Galaxy" },
                ownerName = uiState.ownerName.ifBlank { "Explorer" },
                energyProgress = uiState.energyProgress,
                ownerAvatarUrl = uiState.ownerAvatarUrl,
                useAvatar = uiState.useAvatar,
                avatarConfigId = uiState.avatarConfigId,
                onProfileClick = { onNavigateToProfile(viewModel.currentUserId) },
                onLogout = { showLogoutDialog = true }
            )

            // Search Bar & Similar Vibe Tab
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PremiumSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it }
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExploreTabBar(
                        activeTab = exploreUiState.activeTab,
                        onTabSelected = { tab ->
                            exploreViewModel.switchTab(tab)
                        }
                    )
                    
                    if (exploreUiState.activeTab != ExploreTab.MY_GALAXY) {
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { exploreViewModel.switchTab(ExploreTab.MY_GALAXY) }) {
                            Text("Reset to My Galaxy", color = CyberCyan, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Layer 4: Bottom Interface (Feed Handle + Nav)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(2f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Feed Swipe Handle
            if (exploreUiState.activeTab == ExploreTab.MY_GALAXY && !feedExpanded.value) {
                FeedHandle(
                    onExpand = { feedExpanded.value = true },
                    modifier = Modifier
                        .padding(bottom = 0.dp)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount < -20) {
                                    feedExpanded.value = true
                                }
                            }
                        }
                )
            }

            GalaxyBottomNav(
                currentRoute = if (exploreUiState.activeTab == ExploreTab.NEARBY) "nearby" else if (exploreUiState.activeTab == ExploreTab.MY_GALAXY) "home" else "",
                onNavigate = { route ->
                    when (route) {
                        "home" -> exploreViewModel.switchTab(ExploreTab.MY_GALAXY)
                        "nearby" -> {
                            if (locationPermissionState.status.isGranted) {
                                exploreViewModel.switchTab(ExploreTab.NEARBY)
                            } else {
                                locationPermissionState.launchPermissionRequest()
                            }
                        }
                        "signals" -> onNavigateToSignals()
                        "nebula" -> onNavigateToNebula()
                        "add" -> viewModel.showAddSheet()
                    }
                }
            )
        }

        // Layer 7: Cosmic Feed Sheet
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(if (feedExpanded.value || sheetOffset.value < 1f) 3f else 0f)
                .graphicsLayer { translationY = sheetOffset.value * size.height }
                .align(Alignment.BottomCenter)
        ) {
            CosmicFeedSheet(
                posts = cosmicPosts,
                pulses = pulseSignals,
                currentUserId = viewModel.currentUserId,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                onReact = { post, emoji -> viewModel.reactToPost(post, emoji) },
                onComment = { post -> viewModel.openComments(post) },
                onRepost = { post -> viewModel.openRepost(post) },
                onShare = { post -> viewModel.sharePost(post) },
                onMore = { _ -> /* Handled in premium context menu */ },
                onPostTap = { _ -> /* Navigate to detail */ },
                onAuthorTap = { authorId -> onNavigateToProfile(authorId) },
                onPulseTap = { pulse -> viewModel.openPulse(pulse, pulseSignals) },
                onImageTap = { url, postId -> onNavigateToMediaViewer(url, postId) },
                onAddPulse = { viewModel.showStoryCreator() },
                onAddPost = { viewModel.showAddSheet() },
                onBack = { feedExpanded.value = false }
            )
        }

        // Layer 8: Detail Overlay (Explore)
        if (exploreUiState.showDetailSheet && exploreUiState.selectedGalaxy != null) {
            GalaxyDetailSheet(
                galaxy = exploreUiState.selectedGalaxy!!,
                onVisit = { exploreViewModel.enterVisitMode(exploreUiState.selectedGalaxy!!) },
                onDismiss = { exploreViewModel.dismissDetail() }
            )
        }

        // Layer 9: Visit Galaxy Screen Overlay
        AnimatedVisibility(
            visible = exploreUiState.isVisiting,
            enter = scaleIn(initialScale = 0.3f, animationSpec = tween(600)) + fadeIn(tween(400)),
            exit = scaleOut(targetScale = 0.3f) + fadeOut(tween(300))
        ) {
            exploreUiState.visitingGalaxy?.let { galaxy ->
                VisitGalaxyScreen(
                    userId = galaxy.userId,
                    onBack = { exploreViewModel.exitVisitMode() }
                )
            }
        }

        // Overlays
        if (showLogoutDialog) {
            LogoutDialog(
                username = uiState.ownerName.ifBlank { "Explorer" },
                onConfirm = {
                    showLogoutDialog = false
                    viewModel.logout()
                    onLogout()
                },
                onDismiss = { showLogoutDialog = false }
            )
        }

        if (uiState.activePulse != null) {
            Box(modifier = Modifier.fillMaxSize().zIndex(20f)) {
                PulseViewerScreen(
                    pulses = uiState.activePulseList,
                    initialIndex = uiState.activePulseIndex,
                    onDismiss = { viewModel.closePulse() },
                    onReact = { pulse, emoji -> viewModel.reactToPulse(pulse, emoji) },
                    onReply = { pulse, text -> viewModel.replyToPulse(pulse, text) }
                )
            }
        }
        if (uiState.activeCommentsPost != null) {
            Box(modifier = Modifier.fillMaxSize().zIndex(25f)) {
                CommentSheet(
                    post = uiState.activeCommentsPost!!,
                    comments = uiState.activeCommentsList,
                    currentUserId = viewModel.currentUserId,
                    onPostComment = { text, parentId -> viewModel.postComment(text, parentId) },
                    onDismiss = { viewModel.closeComments() }
                )
            }
        }
        if (uiState.activeRepostPost != null) {
            Box(modifier = Modifier.fillMaxSize().zIndex(26f)) {
                RepostSheet(
                    post = uiState.activeRepostPost!!,
                    onRepost = { viewModel.doRepost(uiState.activeRepostPost!!) },
                    onQuote = { text -> viewModel.doQuoteRepost(uiState.activeRepostPost!!, text) },
                    onDismiss = { viewModel.closeRepost() }
                )
            }
        }
        if (uiState.showAddSheet) {
            Box(Modifier.fillMaxSize().zIndex(10f)) {
                AddElementSheet(
                    onDismiss = { viewModel.hideAddSheet() },
                    onElementChosen = { type -> viewModel.onElementChosen(type) }
                )
            }
        }
        
        // Premium Post Creator (Twitter-Style Multi-Step)
        if (uiState.showPostCreator) {
            Box(Modifier.fillMaxSize().zIndex(30f)) {
                PostCreatorSheet(
                    onDismiss = { viewModel.hidePostCreator() },
                    onPostCreated = { post -> viewModel.createGalaxyPost(post) }
                )
            }
        }

        // Futuristic Story/Pulse Creator (Insta-Style Premium)
        if (uiState.showStoryCreator) {
            Box(Modifier.fillMaxSize().zIndex(40f)) {
                StoryCreatorSheet(
                    onDismiss = { viewModel.hideStoryCreator() },
                    onStoryCreated = { uri, text -> viewModel.createPulse(uri, text) }
                )
            }
        }
    }
}

@Composable
fun FeedHandle(
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "feed_handle")
    val translateY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationY = translateY }
            .clickable(onClick = onExpand),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.KeyboardArrowUp,
            contentDescription = null,
            tint = CyberCyan.copy(alpha = 0.7f),
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = "COSMIC FEED",
            style = MaterialTheme.typography.labelSmall,
            color = CyberCyan.copy(alpha = 0.7f),
            letterSpacing = 2.sp,
            fontFamily = OrbitronFamily,
            fontSize = 9.sp
        )
    }
}
