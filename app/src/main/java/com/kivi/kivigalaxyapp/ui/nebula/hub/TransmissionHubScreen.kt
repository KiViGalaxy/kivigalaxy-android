package com.kivi.kivigalaxyapp.ui.nebula.hub

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.nebula.hub.components.ActiveNowRail
import com.kivi.kivigalaxyapp.ui.nebula.hub.components.ConversationRow
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun TransmissionHubScreen(
    viewModel : TransmissionHubViewModel = hiltViewModel(),
    onOpenChat: (String) -> Unit,
    onViewPulse: (String) -> Unit = {},
    onNewChat : () -> Unit,
    onBack    : () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var isSearchVisible by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        HyperSpaceBackground(intensity = 0.45f)

        Column(modifier = Modifier.fillMaxSize()) {
            // ── PREMIUM FIXED HEADER (Instagram Style) ──────────────────────────
            Surface(
                color = Color(0xCC050714),
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, null, tint = StarWhite)
                        }
                        
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "Nebula",
                                fontFamily = OrbitronFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = StarWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Quantum Transmissions",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan.copy(0.7f),
                                letterSpacing = 0.5.sp,
                                maxLines = 1
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { isSearchVisible = !isSearchVisible }) {
                                Icon(
                                    imageVector = if (isSearchVisible) Icons.Default.Close else Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = if (isSearchVisible) CyberCyan else StarWhite
                                )
                            }
                            IconButton(onClick = onNewChat) {
                                Icon(Icons.Default.Edit, null, tint = StarWhite)
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = isSearchVisible,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                .height(44.dp)
                                .background(Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                                .border(0.5.dp, CyberCyan.copy(0.3f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = { viewModel.onSearch(it) },
                                textStyle = TextStyle(color = StarWhite, fontSize = 14.sp),
                                cursorBrush = SolidColor(CyberCyan),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { inner ->
                                    if (uiState.searchQuery.isEmpty()) {
                                        Text("Search transmissions...", color = StarGray, fontSize = 14.sp)
                                    }
                                    inner()
                                }
                            )
                        }
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                if (uiState.requestCount > 0) {
                    item {
                        Box(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(NebulaPurple.copy(0.1f))
                                .border(0.5.dp, PurpleGlow.copy(0.3f), RoundedCornerShape(12.dp))
                                .clickable { viewModel.openRequests() }
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "📡 ${uiState.requestCount} Incoming Signals",
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                item {
                    Text(
                        "Active Explorers",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan,
                        modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 0.dp, bottom = 12.dp),
                        letterSpacing = 1.5.sp
                    )
                    
                    ActiveNowRail(
                        users = uiState.activeNow,
                        onUserTap = { userId -> 
                            val conv = uiState.conversations.find { it.memberIds.contains(userId) }
                            if (conv?.hasPulse == true) onViewPulse(userId)
                            else viewModel.openDirectChat(userId, onOpenChat)
                        }
                    )
                }

                val regular = uiState.conversations.filter {
                    it.isPinned[uiState.currentUserId] != true &&
                    it.isArchived[uiState.currentUserId] != true &&
                    (uiState.searchQuery.isEmpty() || it.memberNames.any { n -> n.contains(uiState.searchQuery, ignoreCase = true) })
                }

                items(regular, key = { it.id }) { conv ->
                    ConversationRow(
                        conv          = conv,
                        currentUserId = uiState.currentUserId,
                        onClick       = { onOpenChat(conv.id) },
                        onSwipeLeft   = { viewModel.archiveConversation(conv.id) },
                        onSwipeRight  = { viewModel.pinConversation(conv.id, true) },
                        onLongPress   = { viewModel.showConvMenu(conv.id) },
                        onPulseClick  = onViewPulse
                    )
                }
            }
        }
    }
}
