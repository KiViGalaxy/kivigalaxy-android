package com.kivi.kivigalaxyapp.ui.nebula.channel

import com.kivi.kivigalaxyapp.ui.nebula.data.model.Conversation
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message

data class ChannelUiState(
    val currentUserId     : String = "",
    val conversation      : Conversation? = null,
    val messages          : List<Message> = emptyList(),
    val inputText         : String = "",
    val isLoading         : Boolean = false,
    val showScrollToBottom: Boolean = false,
    val error             : String? = null
)
