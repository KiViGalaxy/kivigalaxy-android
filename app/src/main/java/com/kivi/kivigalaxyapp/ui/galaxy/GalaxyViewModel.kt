package com.kivi.kivigalaxyapp.ui.galaxy

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.*
import com.kivi.kivigalaxyapp.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@HiltViewModel
class GalaxyViewModel @Inject constructor(
    private val repository: GalaxyRepository,
    private val profileRepo: ProfileRepository,
    private val feedRepo: FeedRepository,
    private val followRepo: FollowRepository,
    private val exploreRepo: ExploreRepository,
    private val mediaRepo: MediaRepository,
    private val cosmicPostRepo: CosmicPostRepository,
    private val seedRepo: SeedDataRepository,
    private val nebulaRepo: NebulaChatRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(GalaxyUiState())
    val uiState = _uiState.asStateFlow()

    private val _mergeEvent = MutableStateFlow<String?>(null)
    val mergeEvent: StateFlow<String?> = _mergeEvent.asStateFlow()

    val currentUserId: String get() = auth.currentUser?.uid ?: ""

    // Phase 7: Cosmic Posts Feed
    val cosmicPosts: StateFlow<List<CosmicPost>> = cosmicPostRepo
        .observeGlobalFeed()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Pulse Signals (Stories)
    val pulseSignals: StateFlow<List<CosmicPost>> = cosmicPostRepo
        .observePulses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Phase 6: Feed with SNAPCHAT-STYLE SPATIAL DISTRIBUTION
    val feedItems: StateFlow<List<FeedItem>> = feedRepo
        .observeFeed()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val mutualMembers: StateFlow<List<PublicGalaxy>> = followRepo
        .observeMutualIds()
        .flatMapLatest { ids ->
            if (ids.isEmpty()) flowOf(emptyList())
            else combine(ids.map { id ->
                exploreRepo.observePublicGalaxy(id)
            }) { arr -> arr.filterNotNull().toList() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var commentsJob: Job? = null

    init {
        checkAndSeed()
        loadIdentity()
        loadGalaxy()
    }

    private fun checkAndSeed() {
        viewModelScope.launch {
            auth.addAuthStateListener { firebaseAuth ->
                val uid = firebaseAuth.currentUser?.uid
                if (uid != null) {
                    viewModelScope.launch {
                        seedRepo.seedIfNeeded(uid)
                    }
                }
            }
            val uid = auth.currentUser?.uid
            if (uid != null) {
                seedRepo.seedIfNeeded(uid)
            }
        }
    }

    private fun loadIdentity() {
        if (currentUserId.isBlank()) return
        viewModelScope.launch {
            profileRepo.observeProfile(currentUserId).collect { profile ->
                _uiState.update { it.copy(
                    ownerName = profile.displayName,
                    ownerAvatarUrl = profile.photoUrl
                ) }
            }
        }
    }

    private fun loadGalaxy() {
        viewModelScope.launch {
            repository.observeGalaxy().collect { galaxy ->
                _uiState.update {
                    it.copy(
                        galaxyName = galaxy.name,
                        ownerName = it.ownerName.ifBlank { galaxy.ownerName },
                        energyPoints = galaxy.energyPoints,
                        elements = galaxy.elements,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onElementChosen(type: ElementType) {
        _uiState.update { it.copy(pendingElementType = type, showPostCreator = true, showAddSheet = false) }
    }

    fun createGalaxyPost(galaxyPost: GalaxyPost) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true) }
            
            val mediaUrls = mutableListOf<String>()
            galaxyPost.mediaUrls.forEach { uriString ->
                val uri = Uri.parse(uriString)
                mediaRepo.uploadMedia(uri, "galaxy_posts")?.let { mediaUrls.add(it) }
            }

            val angle = Random.nextFloat() * 360f
            val radius = 0.2f + Random.nextFloat() * 0.25f
            val x = 0.5f + radius * cos(Math.toRadians(angle.toDouble())).toFloat()
            val y = 0.5f + radius * sin(Math.toRadians(angle.toDouble())).toFloat()

            // 1. Create Galaxy Element (Internal View)
            val newElement = GalaxyElement(
                type = galaxyPost.type.toElementType(),
                title = galaxyPost.type.label,
                content = galaxyPost.content,
                mediaUrl = mediaUrls.firstOrNull(),
                positionX = x.coerceIn(0.08f, 0.92f),
                positionY = y.coerceIn(0.08f, 0.92f),
                energyValue = galaxyPost.type.energyGain()
            )
            repository.addElement(newElement)

            // 2. Create Cosmic Post (Global Feed View)
            val cosmicPost = CosmicPost(
                text = galaxyPost.content,
                mediaUrls = mediaUrls,
                mediaType = when {
                    mediaUrls.size > 1 -> MediaType.MULTI
                    mediaUrls.isNotEmpty() -> MediaType.IMAGE
                    else -> MediaType.NONE
                },
                planetStyle = PlanetStyle.ROCKY,
                planetColor = galaxyPost.planetColorHex,
                positionX = x,
                positionY = y
            )
            cosmicPostRepo.createPost(cosmicPost)

            _uiState.update {
                it.copy(
                    energyPoints = it.energyPoints + galaxyPost.type.energyGain(),
                    isUploading = false,
                    showPostCreator = false
                )
            }
        }
    }

    private fun PostType.toElementType(): ElementType = when(this) {
        PostType.THOUGHT_PLANET -> ElementType.THOUGHT
        PostType.MEMORY_NEBULA -> ElementType.MEMORY
        PostType.MOOD_STAR -> ElementType.IDEA // Mapping as star vibe
        PostType.IDEA_COMET -> ElementType.IDEA
        else -> ElementType.THOUGHT
    }

    fun onElementMoved(elementId: String, newX: Float, newY: Float) {
        _uiState.update { state ->
            state.copy(
                elements = state.elements.map { element ->
                    if (element.id == elementId) {
                        element.copy(positionX = newX, positionY = newY)
                    } else element
                }
            )
        }
        viewModelScope.launch {
            repository.updateElementPosition(elementId, newX, newY)
        }
    }

    fun onElementSelected(element: GalaxyElement) {
        _uiState.update { it.copy(selectedElement = element) }
    }

    fun reactToPost(post: CosmicPost, emoji: String) {
        viewModelScope.launch {
            cosmicPostRepo.toggleReaction(
                postId = post.id,
                userId = currentUserId,
                emoji = emoji
            )
        }
    }

    // --- Social Actions (Twitter/Insta Premium) ---

    fun openComments(post: CosmicPost) {
        _uiState.update { it.copy(activeCommentsPost = post) }
        commentsJob?.cancel()
        commentsJob = viewModelScope.launch {
            cosmicPostRepo.observeComments(post.id).collect { comments ->
                _uiState.update { it.copy(activeCommentsList = comments) }
            }
        }
    }

    fun closeComments() {
        _uiState.update { it.copy(activeCommentsPost = null, activeCommentsList = emptyList()) }
        commentsJob?.cancel()
    }

    fun postComment(text: String, parentId: String?) {
        val post = _uiState.value.activeCommentsPost ?: return
        viewModelScope.launch {
            cosmicPostRepo.addComment(post.id, text, parentId)
        }
    }

    fun openRepost(post: CosmicPost) {
        _uiState.update { it.copy(activeRepostPost = post) }
    }

    fun closeRepost() {
        _uiState.update { it.copy(activeRepostPost = null) }
    }

    fun doRepost(post: CosmicPost) {
        viewModelScope.launch {
            cosmicPostRepo.repost(post)
            closeRepost()
        }
    }

    fun doQuoteRepost(post: CosmicPost, quoteText: String) {
        viewModelScope.launch {
            cosmicPostRepo.repost(post, quoteText)
            closeRepost()
        }
    }

    fun sharePost(post: CosmicPost) {
        // Implementation for sharing
    }

    // --- Logout ---
    fun logout() {
        auth.signOut()
    }

    // --- Story/Pulse Logic (Premium Insta) ---

    fun openPulse(pulse: CosmicPost, allPulses: List<CosmicPost>) {
        val index = allPulses.indexOfFirst { it.id == pulse.id }
        _uiState.update { it.copy(
            activePulse = pulse, 
            activePulseList = allPulses,
            activePulseIndex = if (index >= 0) index else 0
        ) }
    }

    fun closePulse() {
        _uiState.update { it.copy(activePulse = null, activePulseList = emptyList(), activePulseIndex = -1) }
    }

    fun createPulse(uri: Uri, text: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true) }
            val mediaUrl = mediaRepo.uploadMedia(uri, "pulses")
            if (mediaUrl != null) {
                val pulse = CosmicPost(
                    text = text,
                    mediaUrls = listOf(mediaUrl),
                    mediaType = MediaType.IMAGE,
                    isPulseSignal = true,
                    expiresAt = System.currentTimeMillis() + (24 * 60 * 60 * 1000)
                )
                cosmicPostRepo.createPost(pulse)
            }
            _uiState.update { it.copy(isUploading = false, showStoryCreator = false) }
        }
    }

    fun reactToPulse(pulse: CosmicPost, emoji: String) {
        viewModelScope.launch {
            val roomId = nebulaRepo.getOrCreateRoom(pulse.authorId)
            val msg = NebulaMessage(
                roomId = roomId,
                senderId = currentUserId,
                senderName = auth.currentUser?.displayName ?: "Explorer",
                text = "Reacted $emoji to your Pulse Signal",
                mediaUrl = pulse.mediaUrls.firstOrNull(),
                mediaType = MediaType.IMAGE
            )
            nebulaRepo.sendMessage(roomId, msg)
        }
    }

    fun replyToPulse(pulse: CosmicPost, text: String) {
        viewModelScope.launch {
            val roomId = nebulaRepo.getOrCreateRoom(pulse.authorId)
            val msg = NebulaMessage(
                roomId = roomId,
                senderId = currentUserId,
                senderName = auth.currentUser?.displayName ?: "Explorer",
                text = "Replied to your Pulse Signal: \"$text\"",
                mediaUrl = pulse.mediaUrls.firstOrNull(),
                mediaType = MediaType.IMAGE
            )
            nebulaRepo.sendMessage(roomId, msg)
        }
    }

    fun showAddSheet() {
        _uiState.update { it.copy(showAddSheet = true) }
    }

    fun hideAddSheet() {
        _uiState.update { it.copy(showAddSheet = false) }
    }

    fun showStoryCreator() {
        _uiState.update { it.copy(showStoryCreator = true) }
    }

    fun hideStoryCreator() {
        _uiState.update { it.copy(showStoryCreator = false) }
    }

    fun hidePostCreator() {
        _uiState.update { it.copy(showPostCreator = false) }
    }

    fun onMergeShown() {
        _mergeEvent.value = null
    }
}
