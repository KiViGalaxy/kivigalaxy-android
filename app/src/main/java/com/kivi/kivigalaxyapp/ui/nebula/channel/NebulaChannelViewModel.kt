package com.kivi.kivigalaxyapp.ui.nebula.channel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kivi.kivigalaxyapp.ui.nebula.data.NebulaRepository
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Conversation
import com.kivi.kivigalaxyapp.ui.nebula.data.model.ConversationType
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageStatus
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType
import com.kivi.kivigalaxyapp.ui.nebula.data.model.ReplyPreview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class NebulaChannelViewModel @Inject constructor(
    private val nebulaRepo: NebulaRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChannelUiState(currentUserId = auth.currentUser?.uid ?: "demo_me"))
    val uiState: StateFlow<ChannelUiState> = _uiState.asStateFlow()

    private var conversationId: String? = null
    private var messagesJob: Job? = null
    private var typingJob: Job? = null

    fun init(convId: String) {
        if (conversationId == convId) return
        conversationId = convId
        
        // Reset state
        _uiState.update { it.copy(messages = emptyList(), isLoading = true) }
        
        if (convId.startsWith("demo_")) {
            loadDemoChat(convId)
        } else {
            observeMessages(convId)
            markAsRead(convId)
        }
    }

    private fun loadDemoChat(convId: String) {
        val demoMessages = when (convId) {
            "demo_conv_1" -> getDemoMessagesNova()
            "demo_conv_2" -> getDemoMessagesRex()
            else -> getDemoMessagesGroup()
        }
        
        val demoConv = when (convId) {
            "demo_conv_1" -> Conversation(
                id = "demo_conv_1",
                memberIds = listOf("demo_me", "demo_nova"),
                memberNames = listOf("You", "Nova Explorer"),
                memberColors = listOf(0xFF7B2FFF, 0xFF00E5FF),
                onlineMembers = listOf("demo_nova")
            )
            "demo_conv_2" -> Conversation(
                id = "demo_conv_2",
                memberIds = listOf("demo_me", "demo_rex"),
                memberNames = listOf("You", "Captain Rex"),
                memberColors = listOf(0xFF7B2FFF, 0xFFFF4081),
                typingMembers = listOf("demo_rex")
            )
            else -> Conversation(
                id = "demo_conv_3",
                type = ConversationType.GROUP,
                groupName = "Alpha Centauri Team",
                memberIds = listOf("demo_me", "demo_nova", "demo_rex"),
                memberNames = listOf("You", "Nova Explorer", "Captain Rex"),
                memberColors = listOf(0xFF7B2FFF, 0xFF00E5FF, 0xFFFF4081)
            )
        }

        _uiState.update { it.copy(
            messages = demoMessages,
            conversation = demoConv,
            isLoading = false
        ) }
    }

    private fun observeMessages(convId: String) {
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            nebulaRepo.observeMessages(convId)
                .onStart { _uiState.update { it.copy(isLoading = false) } }
                .catch { e -> _uiState.update { it.copy(error = e.message) } }
                .collect { messages ->
                    _uiState.update { it.copy(messages = messages) }
                }
        }
    }

    private fun markAsRead(convId: String) {
        viewModelScope.launch {
            nebulaRepo.markRead(convId)
        }
    }

    fun onTextChange(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun startTyping() {
        val convId = conversationId ?: return
        if (convId.startsWith("demo_")) return
        typingJob?.cancel()
        typingJob = viewModelScope.launch {
            nebulaRepo.setTyping(convId, true)
            delay(3000)
            nebulaRepo.setTyping(convId, false)
        }
    }

    fun stopTyping() {
        val convId = conversationId ?: return
        if (convId.startsWith("demo_")) return
        typingJob?.cancel()
        viewModelScope.launch {
            nebulaRepo.setTyping(convId, false)
        }
    }

    fun sendMessage(text: String, replyTo: Message?) {
        val convId = conversationId ?: return
        if (text.isBlank() && replyTo == null) return

        val myId = auth.currentUser?.uid ?: "demo_me"
        val myName = auth.currentUser?.displayName ?: "Explorer"

        val message = Message(
            id = UUID.randomUUID().toString(),
            conversationId = convId,
            senderId = myId,
            senderName = myName,
            senderAvatarUrl = auth.currentUser?.photoUrl?.toString(),
            text = text,
            type = MessageType.TEXT,
            replyToId = replyTo?.id,
            replyToPreview = replyTo?.let {
                ReplyPreview(
                    messageId = it.id,
                    senderName = it.senderName,
                    text = it.text,
                    mediaUrl = it.mediaUrl,
                    type = it.type
                )
            },
            status = MessageStatus.SENT,
            timestamp = System.currentTimeMillis()
        )

        if (convId.startsWith("demo_")) {
            _uiState.update { it.copy(
                messages = it.messages + message,
                inputText = ""
            ) }
            simulateEchoResponse(text)
        } else {
            viewModelScope.launch {
                nebulaRepo.sendMessage(convId, message)
                _uiState.update { it.copy(inputText = "") }
                nebulaRepo.setTyping(convId, false)
            }
        }
    }

    private fun simulateEchoResponse(text: String) {
        viewModelScope.launch {
            delay(1500)
            val response = Message(
                id = UUID.randomUUID().toString(),
                conversationId = conversationId!!,
                senderId = "demo_bot",
                senderName = "Nebula Echo",
                senderColor = 0xFF00E5FF,
                text = "Transmission received: \"$text\". The galaxy is vast, but our signals are strong.",
                type = MessageType.TEXT,
                timestamp = System.currentTimeMillis(),
                status = MessageStatus.SENT
            )
            _uiState.update { it.copy(messages = it.messages + response) }
        }
    }

    fun sendImages(uris: List<Uri>) {
        val convId = conversationId ?: return
        if (convId.startsWith("demo_")) {
            // Mock image send
            val msg = Message(
                id = UUID.randomUUID().toString(),
                conversationId = convId,
                senderId = "demo_me",
                senderName = "Explorer",
                type = MessageType.IMAGE,
                mediaUrl = uris.firstOrNull()?.toString(),
                timestamp = System.currentTimeMillis()
            )
            _uiState.update { it.copy(messages = it.messages + msg) }
            return
        }
        viewModelScope.launch {
            nebulaRepo.sendImages(convId, uris)
        }
    }

    fun sendVideo(uri: Uri) {
        val convId = conversationId ?: return
        if (convId.startsWith("demo_")) return
        viewModelScope.launch {
            nebulaRepo.sendVideo(convId, uri)
        }
    }

    fun sendVoiceNote(duration: Long, waveform: List<Float>) {
        val convId = conversationId ?: return
        if (convId.startsWith("demo_")) {
             val msg = Message(
                id = UUID.randomUUID().toString(),
                conversationId = convId,
                senderId = "demo_me",
                senderName = "Explorer",
                type = MessageType.VOICE,
                voiceDuration = duration,
                voiceWaveform = waveform,
                timestamp = System.currentTimeMillis()
            )
            _uiState.update { it.copy(messages = it.messages + msg) }
            return
        }
    }

    fun toggleReaction(messageId: String, emoji: String) {
        val convId = conversationId ?: return
        if (convId.startsWith("demo_")) {
            _uiState.update { state ->
                val updated = state.messages.map { msg ->
                    if (msg.id == messageId) {
                        val current = msg.reactions[emoji]?.toMutableList() ?: mutableListOf()
                        if (state.currentUserId in current) current.remove(state.currentUserId)
                        else current.add(state.currentUserId)
                        
                        val newReactions = msg.reactions.toMutableMap()
                        if (current.isEmpty()) newReactions.remove(emoji)
                        else newReactions[emoji] = current
                        
                        msg.copy(reactions = newReactions)
                    } else msg
                }
                state.copy(messages = updated)
            }
            return
        }
        viewModelScope.launch {
            nebulaRepo.toggleReaction(convId, messageId, emoji)
        }
    }

    fun deleteMessage(messageId: String) {
        val convId = conversationId ?: return
        if (convId.startsWith("demo_")) {
            _uiState.update { it.copy(messages = it.messages.filter { m -> m.id != messageId }) }
            return
        }
        viewModelScope.launch {
            nebulaRepo.deleteMessage(convId, messageId)
        }
    }

    fun unsendMessage(messageId: String) {
        val convId = conversationId ?: return
        if (convId.startsWith("demo_")) {
             _uiState.update { state ->
                val updated = state.messages.map {
                    if (it.id == messageId) it.copy(isDeleted = true) else it
                }
                state.copy(messages = updated)
            }
            return
        }
        viewModelScope.launch {
            nebulaRepo.unsendMessage(convId, messageId)
        }
    }

    fun toggleNovaBurst() {
        val convId = conversationId ?: return
        if (convId.startsWith("demo_")) {
            _uiState.update { state ->
                val current = state.conversation?.novaBurstActive ?: false
                state.copy(conversation = state.conversation?.copy(novaBurstActive = !current))
            }
            return
        }
        viewModelScope.launch {
            nebulaRepo.toggleNovaBurst(convId)
        }
    }

    fun toggleMute() {}
    fun blockUser() {}
    fun openMedia(url: String, type: MessageType) {}
    fun openPost(postId: String) {}
    fun copyMessage(message: Message) {}
    fun toggleEmojiPicker() {}
    fun openCamera() {}

    private fun getDemoMessagesNova() = listOf(
        Message(
            id = "m1", senderId = "demo_nova", senderName = "Nova Explorer",
            text = "Welcome to the Nova Station! 🚀", timestamp = System.currentTimeMillis() - 100000
        ),
        Message(
            id = "m2", senderId = "demo_me", senderName = "You",
            text = "Thanks! The view here is incredible.", timestamp = System.currentTimeMillis() - 80000
        ),
        Message(
            id = "m3", senderId = "demo_nova", senderName = "Nova Explorer",
            text = "Wait until you see the nebula at peak resonance.", timestamp = System.currentTimeMillis() - 50000
        )
    )

    private fun getDemoMessagesRex() = listOf(
        Message(
            id = "r1", senderId = "demo_rex", senderName = "Captain Rex",
            text = "Scanning for unknown signals in the sector...", timestamp = System.currentTimeMillis() - 500000
        ),
        Message(
            id = "r2", senderId = "demo_rex", senderName = "Captain Rex",
            type = MessageType.IMAGE, mediaUrl = "https://picsum.photos/seed/space/400/600",
            text = "Spotted something near the event horizon.", timestamp = System.currentTimeMillis() - 300000
        )
    )

    private fun getDemoMessagesGroup() = listOf(
        Message(
            id = "g1", senderId = "demo_nova", senderName = "Nova Explorer", senderColor = 0xFF00E5FF,
            text = "Team, are we ready for the jump?", timestamp = System.currentTimeMillis() - 200000
        ),
        Message(
            id = "g2", senderId = "demo_rex", senderName = "Captain Rex", senderColor = 0xFFFF4081,
            text = "Engines at 100%. Ready on your mark.", timestamp = System.currentTimeMillis() - 150000
        ),
        Message(
            id = "g3", senderId = "demo_me", senderName = "You",
            text = "Mark! 🌌", timestamp = System.currentTimeMillis() - 100000
        )
    )
}
