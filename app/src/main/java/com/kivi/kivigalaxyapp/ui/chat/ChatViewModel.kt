package com.kivi.kivigalaxyapp.ui.chat

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.data.model.MediaType
import com.kivi.kivigalaxyapp.data.model.NebulaMessage
import com.kivi.kivigalaxyapp.data.repository.NebulaChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<NebulaMessage> = emptyList(),
    val otherId: String? = null,
    val otherName: String = "",
    val otherAvatarUrl: String? = null,
    val isOtherOnline: Boolean = false,
    val lastSeen: String = "Unknown",
    val otherIsTyping: Boolean = false,
    val currentUserId: String = "",
    val isLoading: Boolean = false,
    val hasPulse: Boolean = false,
    val isPulseSeen: Boolean = false
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val nebulaChatRepository: NebulaChatRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState = _uiState.asStateFlow()

    private var messagesJob: Job? = null
    private var typingJob: Job? = null

    init {
        _uiState.update { it.copy(currentUserId = auth.currentUser?.uid ?: "demo_me") }
    }

    fun loadChat(roomId: String) {
        messagesJob?.cancel()
        typingJob?.cancel()

        val currentId = auth.currentUser?.uid ?: "demo_me"
        val otherUserId = roomId.split("_").firstOrNull { it != currentId && it != "demo" && it != "conv" } ?: ""
        
        // Mocking some data for demo purposes to match the "Super Premium" feel
        val isDemo = roomId.startsWith("demo_")
        val demoName = otherUserId.replaceFirstChar { it.uppercase() }
        
        _uiState.update { it.copy(
            otherId = otherUserId, 
            currentUserId = currentId,
            otherName = if (isDemo) demoName else it.otherName,
            otherAvatarUrl = if (isDemo) "https://api.dicebear.com/7.x/avataaars/svg?seed=$otherUserId" else it.otherAvatarUrl,
            hasPulse = otherUserId.hashCode() % 2 == 0,
            isPulseSeen = otherUserId.hashCode() % 3 == 0,
            isOtherOnline = true
        ) }

        // Observe messages
        messagesJob = nebulaChatRepository.observeMessages(roomId)
            .onEach { messages ->
                _uiState.update { it.copy(messages = messages, isLoading = false) }
                // Mark messages as read
                nebulaChatRepository.markRead(roomId)
            }
            .launchIn(viewModelScope)

        // Observe typing status
        typingJob = nebulaChatRepository.observeOtherTyping(roomId, otherUserId)
            .onEach { isTyping ->
                _uiState.update { it.copy(otherIsTyping = isTyping) }
            }
            .launchIn(viewModelScope)
    }

    fun sendMessage(roomId: String, text: String, replyToId: String? = null, replyPreview: String? = null) {
        viewModelScope.launch {
            val message = NebulaMessage(
                roomId = roomId,
                senderId = uiState.value.currentUserId,
                senderName = auth.currentUser?.displayName ?: "Explorer",
                text = text,
                replyToId = replyToId,
                replyPreview = replyPreview
            )
            nebulaChatRepository.sendMessage(roomId, message)
            nebulaChatRepository.setTyping(roomId, false)
        }
    }

    fun sendMedia(roomId: String, uri: Uri, type: MediaType) {
        viewModelScope.launch {
            try {
                nebulaChatRepository.sendMedia(roomId, uri, type)
            } catch (e: Exception) {
                // Handle upload error
            }
        }
    }

    fun onTyping(roomId: String) {
        viewModelScope.launch {
            nebulaChatRepository.setTyping(roomId, true)
        }
    }

    fun reactToMessage(messageId: String, emoji: String) {
        val roomId = uiState.value.messages.find { it.id == messageId }?.roomId ?: return
        viewModelScope.launch {
            nebulaChatRepository.reactToMessage(roomId, messageId, emoji)
        }
    }
}
