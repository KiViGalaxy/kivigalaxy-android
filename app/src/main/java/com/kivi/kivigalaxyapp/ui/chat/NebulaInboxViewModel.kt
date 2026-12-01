package com.kivi.kivigalaxyapp.ui.chat

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.NebulaChatRoom
import com.kivi.kivigalaxyapp.data.repository.NebulaChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class InboxUiState(
    val chatRooms: List<NebulaChatRoom> = emptyList(),
    val activeUsers: List<NebulaChatRoom> = emptyList(),
    val currentUserId: String = "",
    val isLoading: Boolean = true,
    val searchQuery: String = ""
)

@HiltViewModel
class NebulaInboxViewModel @Inject constructor(
    private val chatRepo: NebulaChatRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(InboxUiState())
    val uiState: StateFlow<InboxUiState> = _uiState.asStateFlow()

    init {
        val me = auth.currentUser?.uid ?: "me_123"
        _uiState.update { it.copy(currentUserId = me) }
        
        // Professionally curated diverse galactic explorers for a premium feel
        val demoRooms = listOf(
            NebulaChatRoom(
                id = "conv_1",
                memberIds = listOf(me, "u1"),
                memberNames = listOf("Me", "Nova Prime"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Nova"),
                lastMessage = "The cosmic signals are strengthening...",
                lastMessageTime = System.currentTimeMillis() - 50000,
                lastSenderId = "u1",
                unreadCounts = mapOf(me to 2),
                hasPulse = true,
                isPulseSeen = false
            ),
            NebulaChatRoom(
                id = "conv_2",
                memberIds = listOf(me, "u2"),
                memberNames = listOf("Me", "Stellar Explorer"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Stellar"),
                lastMessage = "Did you see the supernova in Sector 7?",
                lastMessageTime = System.currentTimeMillis() - 3600000,
                lastSenderId = "u2",
                hasPulse = true,
                isPulseSeen = true
            ),
            NebulaChatRoom(
                id = "conv_3",
                memberIds = listOf(me, "u3"),
                memberNames = listOf("Me", "Commander Andromeda of the Void Fleet"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Andromeda"),
                lastMessage = "Ready for hyperjump? Final coordinates received.",
                lastMessageTime = System.currentTimeMillis() - 7200000,
                lastSenderId = "u3",
                hasPulse = false
            ),
            NebulaChatRoom(
                id = "conv_4",
                memberIds = listOf(me, "u4"),
                memberNames = listOf("Me", "Orion Pax"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Orion"),
                lastMessage = "Approaching the nebula. Dark matter levels rising.",
                lastMessageTime = System.currentTimeMillis() - 100000,
                lastSenderId = "u4",
                unreadCounts = mapOf(me to 1),
                hasPulse = true,
                isPulseSeen = false
            ),
            NebulaChatRoom(
                id = "conv_5",
                memberIds = listOf(me, "u5"),
                memberNames = listOf("Me", "Lyra Sun-Walker"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Lyra"),
                lastMessage = "Signal received from the core. Returning home.",
                lastMessageTime = System.currentTimeMillis() - 86400000,
                lastSenderId = "u5",
                hasPulse = true,
                isPulseSeen = false
            ),
            NebulaChatRoom(
                id = "conv_6",
                memberIds = listOf(me, "u6"),
                memberNames = listOf("Me", "Draco"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Draco"),
                lastMessage = "Waiting for your quantum signature.",
                lastMessageTime = System.currentTimeMillis() - 300000,
                lastSenderId = "u6",
                hasPulse = false
            ),
            NebulaChatRoom(
                id = "conv_7",
                memberIds = listOf(me, "u7"),
                memberNames = listOf("Me", "Cygnus Major"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Cygnus"),
                lastMessage = "Transmission end. Safe travels through the void.",
                lastMessageTime = System.currentTimeMillis() - 450000,
                lastSenderId = "u7",
                hasPulse = true,
                isPulseSeen = true
            ),
            NebulaChatRoom(
                id = "conv_8",
                memberIds = listOf(me, "u8"),
                memberNames = listOf("Me", "Vega Alpha"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Vega"),
                lastMessage = "Copy that. All systems operational.",
                lastMessageTime = System.currentTimeMillis() - 600000,
                lastSenderId = "me",
                hasPulse = true,
                isPulseSeen = false
            ),
            NebulaChatRoom(
                id = "conv_9",
                memberIds = listOf(me, "u9"),
                memberNames = listOf("Me", "Altair"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Altair"),
                lastMessage = "Over and out.",
                lastMessageTime = System.currentTimeMillis() - 900000,
                lastSenderId = "u9",
                hasPulse = false
            ),
            NebulaChatRoom(
                id = "conv_10",
                memberIds = listOf(me, "u10"),
                memberNames = listOf("Me", "Rigel Star-Lord"),
                memberAvatarUrls = listOf(null, "https://api.dicebear.com/7.x/avataaars/svg?seed=Rigel"),
                lastMessage = "Entering the event horizon now.",
                lastMessageTime = System.currentTimeMillis() - 1200000,
                lastSenderId = "u10",
                hasPulse = true,
                isPulseSeen = false
            )
        )

        _uiState.update { it.copy(
            chatRooms = demoRooms,
            activeUsers = demoRooms.filter { r -> r.isActive },
            isLoading = false
        ) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
