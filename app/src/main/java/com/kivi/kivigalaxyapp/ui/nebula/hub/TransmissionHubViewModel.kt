package com.kivi.kivigalaxyapp.ui.nebula.hub

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.data.repository.ExploreRepository
import com.kivi.kivigalaxyapp.ui.nebula.data.NebulaRepository
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Conversation
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransmissionHubViewModel @Inject constructor(
    private val nebulaRepo: NebulaRepository,
    private val exploreRepo: ExploreRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val currentId = auth.currentUser?.uid ?: "demo_me"
    private val _uiState = MutableStateFlow(HubUiState(currentUserId = currentId))
    val uiState: StateFlow<HubUiState> = _uiState.asStateFlow()

    init {
        observeConversations()
        loadActiveNow()
    }

    private fun observeConversations() {
        viewModelScope.launch {
            nebulaRepo.observeConversations()
                .onStart { _uiState.update { it.copy(isLoading = true) } }
                .collect { conversations ->
                    val allConvs = (getDemoConversations() + conversations).distinctBy { it.id }
                    _uiState.update { 
                        it.copy(
                            conversations = allConvs,
                            isLoading = false 
                        ) 
                    }
                }
        }
    }

    private fun loadActiveNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(activeNow = getDemoActiveUsers()) }
        }
    }

    fun onSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openDirectChat(otherUserId: String, onNavigate: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val convId = nebulaRepo.getOrCreateConversation(otherUserId)
                onNavigate(convId)
            } catch (e: Exception) {
                if (otherUserId.startsWith("demo_")) {
                    onNavigate("demo_conv_${otherUserId.removePrefix("demo_")}")
                }
            }
        }
    }

    fun pinConversation(id: String, pin: Boolean) {
        viewModelScope.launch {
            nebulaRepo.pinConversation(id, pin) 
        }
    }

    fun archiveConversation(id: String) {
        viewModelScope.launch {
            nebulaRepo.archiveConversation(id)
        }
    }

    fun openRequests() {}
    fun showConvMenu(id: String) {}

    private fun getDemoConversations() = listOf(
        Conversation(
            id = "demo_conv_nova",
            memberIds = listOf(currentId, "demo_nova"),
            memberNames = listOf("You", "Nova Explorer"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Nova"),
            lastMessage = "The nebula is forming beautifully! 🌌",
            lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 5,
            unreadCounts = mapOf(currentId to 2),
            onlineMembers = listOf("demo_nova"),
            hasPulse = true, isPulseSeen = false
        ),
        Conversation(
            id = "demo_conv_rex",
            memberIds = listOf(currentId, "demo_rex"),
            memberNames = listOf("You", "Captain Rex"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Rex"),
            lastMessage = "Incoming asteroid drop!",
            lastMessageType = MessageType.IMAGE,
            lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 60,
            hasPulse = true, isPulseSeen = true
        ),
        Conversation(
            id = "demo_conv_luna",
            memberIds = listOf(currentId, "demo_luna"),
            memberNames = listOf("You", "Luna Moons"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Luna"),
            lastMessage = "Ready for the eclipse?",
            lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 120,
            hasPulse = true, isPulseSeen = false
        ),
        Conversation(
            id = "demo_conv_zane",
            memberIds = listOf(currentId, "demo_zane"),
            memberNames = listOf("You", "Zane Void"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Zane"),
            lastMessage = "Dark matter detected.",
            lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 300,
            hasPulse = false
        ),
        Conversation(
            id = "demo_conv_stella",
            memberIds = listOf(currentId, "demo_stella"),
            memberNames = listOf("You", "Stella Star"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Stella"),
            lastMessage = "The binary system is glowing.",
            lastMessageTime = System.currentTimeMillis() - 86400000,
            hasPulse = true, isPulseSeen = false
        ),
        Conversation(
            id = "demo_conv_orion",
            memberIds = listOf(currentId, "demo_orion"),
            memberNames = listOf("You", "Orion Hunter"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Orion"),
            lastMessage = "Found a new wormhole.",
            lastMessageTime = System.currentTimeMillis() - 45000,
            unreadCounts = mapOf(currentId to 1),
            hasPulse = true, isPulseSeen = false
        ),
        Conversation(
            id = "demo_conv_vega",
            memberIds = listOf(currentId, "demo_vega"),
            memberNames = listOf("You", "Vega Pilot"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Vega"),
            lastMessage = "Engine nominal.",
            lastMessageTime = System.currentTimeMillis() - 600000,
            hasPulse = false
        ),
        Conversation(
            id = "demo_conv_altair",
            memberIds = listOf(currentId, "demo_altair"),
            memberNames = listOf("You", "Altair Commander"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Altair"),
            lastMessage = "Coordinates locked.",
            lastMessageTime = System.currentTimeMillis() - 900000,
            hasPulse = true, isPulseSeen = true
        ),
        Conversation(
            id = "demo_conv_rigel",
            memberIds = listOf(currentId, "demo_rigel"),
            memberNames = listOf("You", "Rigel Scout"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Rigel"),
            lastMessage = "Fueling up at the station.",
            lastMessageTime = System.currentTimeMillis() - 1200000,
            hasPulse = true, isPulseSeen = false
        ),
        Conversation(
            id = "demo_conv_draco",
            memberIds = listOf(currentId, "demo_draco"),
            memberNames = listOf("You", "Draco Keeper"),
            memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Draco"),
            lastMessage = "The constellation is moving.",
            lastMessageTime = System.currentTimeMillis() - 1500000,
            hasPulse = false
        )
    )

    private fun getDemoActiveUsers() = listOf(
        PublicGalaxy(userId = "demo_nova", ownerName = "Nova Explorer", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Nova"),
        PublicGalaxy(userId = "demo_rex", ownerName = "Captain Rex", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Rex"),
        PublicGalaxy(userId = "demo_luna", ownerName = "Luna Moons", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Luna"),
        PublicGalaxy(userId = "demo_zane", ownerName = "Zane Void", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Zane"),
        PublicGalaxy(userId = "demo_stella", ownerName = "Stella Star", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Stella"),
        PublicGalaxy(userId = "demo_orion", ownerName = "Orion Hunter", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Orion"),
        PublicGalaxy(userId = "demo_vega", ownerName = "Vega Pilot", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Vega"),
        PublicGalaxy(userId = "demo_altair", ownerName = "Altair Commander", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Altair"),
        PublicGalaxy(userId = "demo_rigel", ownerName = "Rigel Scout", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Rigel"),
        PublicGalaxy(userId = "demo_draco", ownerName = "Draco Keeper", avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=Draco")
    )
}
