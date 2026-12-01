package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.nebula.data.model.Message
import com.kivi.kivigalaxyapp.ui.nebula.data.model.MessageType
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MessageList(
    messages      : List<Message>,
    currentUserId : String,
    listState     : LazyListState,
    onLongPress   : (Message) -> Unit,
    onReply       : (Message) -> Unit,
    onReactionTap : (Message, String) -> Unit,
    onMediaTap    : (String, MessageType) -> Unit,
    onPostTap     : (String) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp, top = 8.dp)
    ) {
        itemsIndexed(
            items = messages,
            key = { _, msg -> msg.id }
        ) { index, message ->
            val prevMsg = if (index > 0) messages[index - 1] else null
            val nextMsg = if (index < messages.size - 1) messages[index + 1] else null

            // Date separator
            if (shouldShowDateSeparator(message, prevMsg)) {
                DateSeparator(timestamp = message.timestamp)
            }

            MessageItem(
                message       = message,
                prevMessage   = prevMsg,
                nextMessage   = nextMsg,
                currentUserId = currentUserId,
                onLongPress   = { onLongPress(message) },
                onReply       = { onReply(message) },
                onReactionTap = { emoji -> onReactionTap(message, emoji) },
                onMediaTap    = onMediaTap,
                onPostTap     = onPostTap
            )
        }
    }
}

private fun shouldShowDateSeparator(message: Message, prevMessage: Message?): Boolean {
    if (prevMessage == null) return true
    val cal1 = Calendar.getInstance().apply { timeInMillis = message.timestamp }
    val cal2 = Calendar.getInstance().apply { timeInMillis = prevMessage.timestamp }
    return cal1.get(Calendar.DAY_OF_YEAR) != cal2.get(Calendar.DAY_OF_YEAR) ||
           cal1.get(Calendar.YEAR) != cal2.get(Calendar.YEAR)
}

@Composable
fun DateSeparator(timestamp: Long) {
    val dateText = rememberDateText(timestamp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dateText,
            fontSize = 11.sp,
            color = StarGray.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun rememberDateText(timestamp: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    val now = Calendar.getInstance()
    
    return when {
        cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
        cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR) -> "TODAY"
        
        cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
        cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR) - 1 -> "YESTERDAY"
        
        else -> SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(timestamp)).uppercase()
    }
}
