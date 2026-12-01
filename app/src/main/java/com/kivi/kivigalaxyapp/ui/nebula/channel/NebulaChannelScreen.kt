package com.kivi.kivigalaxyapp.ui.nebula.channel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.nebula.channel.components.*
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.nebula.media.MediaPickerSheet
import com.kivi.kivigalaxyapp.ui.nebula.media.VoiceRecorderOverlay
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import kotlinx.coroutines.launch

@Composable
fun NebulaChannelScreen(
    conversationId: String,
    viewModel : NebulaChannelViewModel = hiltViewModel(),
    onBack    : () -> Unit,
    onViewProfile: (String) -> Unit
) {
    val uiState      by viewModel.uiState.collectAsStateWithLifecycle()
    val listState     = rememberLazyListState()
    val scope         = rememberCoroutineScope()
    
    var showReactionSheet by remember { mutableStateOf<Message?>(null) }
    var replyingTo   by remember { mutableStateOf<Message?>(null) }
    var showMediaPicker by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }

    LaunchedEffect(conversationId) {
        viewModel.init(conversationId)
    }

    // Auto scroll to bottom on new messages
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // ── BACKGROUND ─────────────────────────────────────────────
        HyperSpaceBackground(intensity = 0.30f)

        // Subtle vignette overlay for chat focus
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color(0x55000000)),
                    Offset(size.width / 2f, size.height / 2f),
                    size.maxDimension * 0.8f
                )
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            val conversation = uiState.conversation

            // ── CHANNEL HEADER ───────────────────────────────────────
            ChannelHeader(
                conversation  = conversation,
                currentUserId = uiState.currentUserId,
                onBack        = onBack,
                onViewProfile = onViewProfile,
                onNovaBurst   = { viewModel.toggleNovaBurst() },
                onMute        = { viewModel.toggleMute() },
                onBlock       = { viewModel.blockUser() }
            )

            // ── NOVA BURST BANNER ────────────────────────────────────
            if (conversation?.novaBurstActive == true) {
                NovaBurstBanner(timer = conversation.novaBurstTimer)
            }

            // ── MESSAGE LIST ─────────────────────────────────────────
            Box(modifier = Modifier.weight(1f)) {
                MessageList(
                    messages      = uiState.messages,
                    currentUserId = uiState.currentUserId,
                    listState     = listState,
                    onLongPress   = { message -> showReactionSheet = message },
                    onReply       = { message -> replyingTo = message },
                    onReactionTap = { msg, emoji -> viewModel.toggleReaction(msg.id, emoji) },
                    onMediaTap    = { url, type -> viewModel.openMedia(url, type) },
                    onPostTap     = { postId -> viewModel.openPost(postId) }
                )

                // Scroll to bottom FAB
                val showScrollToBottom by remember {
                    derivedStateOf {
                        listState.firstVisibleItemIndex < uiState.messages.size - 5
                    }
                }
                
                // Explicitly calling the top-level AnimatedVisibility to avoid ColumnScope ambiguity inside Box
                androidx.compose.animation.AnimatedVisibility(
                    visible = showScrollToBottom,
                    modifier= Modifier.align(Alignment.BottomEnd).padding(16.dp),
                    enter   = scaleIn(), exit = scaleOut()
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .drawBehind {
                                drawCircle(Color(0xFF0A0E2A))
                                drawCircle(CyberCyan.copy(0.5f),
                                    style = Stroke(1.dp.toPx()))
                            }
                            .clickable {
                                scope.launch {
                                    if (uiState.messages.isNotEmpty()) {
                                        listState.animateScrollToItem(uiState.messages.size - 1)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("↓", color = CyberCyan, fontSize = 16.sp)
                    }
                }
            }

            // ── REPLY BAR ────────────────────────────────────────────
            AnimatedVisibility(
                visible = replyingTo != null,
                enter   = slideInVertically { it },
                exit    = slideOutVertically { it }
            ) {
                replyingTo?.let { msg ->
                    ReplyPreviewBar(
                        message   = msg,
                        onDismiss = { replyingTo = null }
                    )
                }
            }

            // ── INPUT BAR ────────────────────────────────────────────
            InputBar(
                text          = uiState.inputText,
                onTextChange  = {
                    viewModel.onTextChange(it)
                    if (it.isNotEmpty()) viewModel.startTyping()
                    else viewModel.stopTyping()
                },
                onSend        = {
                    viewModel.sendMessage(
                        text      = uiState.inputText,
                        replyTo   = replyingTo
                    )
                    replyingTo = null
                },
                onMediaTap    = { showMediaPicker = true },
                onVoiceHold   = { isRecordingVoice = true },
                onVoiceRelease= { duration, waveform ->
                    isRecordingVoice = false
                    viewModel.sendVoiceNote(duration, waveform)
                },
                onEmoji       = { viewModel.toggleEmojiPicker() },
                onCamera      = { viewModel.openCamera() },
                hasText       = uiState.inputText.isNotEmpty(),
                modifier      = Modifier.navigationBarsPadding().imePadding()
            )
        }

        // ── OVERLAYS ─────────────────────────────────────────────────

        // Reaction sheet
        showReactionSheet?.let { message ->
            CosmicReactionSheet(
                message      = message,
                currentUserId= uiState.currentUserId,
                onReact      = { emoji ->
                    viewModel.toggleReaction(message.id, emoji)
                    showReactionSheet = null
                },
                onReply      = {
                    replyingTo = message
                    showReactionSheet = null
                },
                onCopy       = {
                    viewModel.copyMessage(message)
                    showReactionSheet = null
                },
                onDelete     = {
                    viewModel.deleteMessage(message.id)
                    showReactionSheet = null
                },
                onUnsend     = {
                    viewModel.unsendMessage(message.id)
                    showReactionSheet = null
                },
                isMine       = message.senderId == uiState.currentUserId,
                onDismiss    = { showReactionSheet = null }
            )
        }

        // Voice recording overlay
        if (isRecordingVoice) {
            VoiceRecorderOverlay(
                onCancel  = { isRecordingVoice = false },
                onSend    = { duration, waveform ->
                    isRecordingVoice = false
                    viewModel.sendVoiceNote(duration, waveform)
                }
            )
        }
        
        // Media Picker
        if (showMediaPicker) {
            MediaPickerSheet(
                onImageSelected = { uris -> 
                    viewModel.sendImages(uris)
                    showMediaPicker = false 
                },
                onVideoSelected = { uri -> 
                    viewModel.sendVideo(uri)
                    showMediaPicker = false
                },
                onDismiss = { showMediaPicker = false }
            )
        }
    }
}
