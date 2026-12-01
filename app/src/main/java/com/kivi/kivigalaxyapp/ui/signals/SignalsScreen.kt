package com.kivi.kivigalaxyapp.ui.signals

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.onboarding.components.GalaxyBackground
import com.kivi.kivigalaxyapp.ui.signals.components.SignalBadge
import com.kivi.kivigalaxyapp.ui.signals.components.SignalItem
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun SignalsScreen(
    viewModel: SignalsViewModel = hiltViewModel(),
    onNavigateToGalaxy: (String) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.markAllRead()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GalaxyBackground(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 52.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Signals",
                    style = MaterialTheme.typography.headlineMedium,
                    color = StarWhite,
                    fontFamily = OrbitronFamily
                )
                if (uiState.unreadCount > 0) {
                    SignalBadge(count = uiState.unreadCount)
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CyberCyan)
                }
            } else if (uiState.signals.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No signals yet", color = StarWhite)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        items = uiState.signals,
                        key = { _, signal -> signal.id }
                    ) { index, signal ->
                        var appeared by remember { mutableStateOf(false) }
                        val appearAlpha by animateFloatAsState(
                            targetValue = if (appeared) 1f else 0f,
                            animationSpec = tween(300, delayMillis = index * 50),
                            label = "appear"
                        )
                        LaunchedEffect(Unit) { appeared = true }

                        SignalItem(
                            signal = signal,
                            modifier = Modifier.graphicsLayer { alpha = appearAlpha },
                            onTap = {
                                if (signal.fromUserId.isNotEmpty()) {
                                    onNavigateToGalaxy(signal.fromUserId)
                                }
                            }
                        )
                    }

                    if (uiState.hasMore) {
                        item {
                            LaunchedEffect(Unit) { viewModel.loadMore() }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = CyberCyan,
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
