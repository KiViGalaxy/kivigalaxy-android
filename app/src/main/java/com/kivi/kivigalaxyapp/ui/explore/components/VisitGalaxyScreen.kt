package com.kivi.kivigalaxyapp.ui.explore.components

import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.data.model.GalaxyElement
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.explore.VisitGalaxyViewModel
import com.kivi.kivigalaxyapp.ui.follow.components.FollowButton
import com.kivi.kivigalaxyapp.ui.galaxy.components.GalaxyCanvas
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun VisitGalaxyScreen(
    userId: String,
    onBack: () -> Unit,
    viewModel: VisitGalaxyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        HyperSpaceBackground(modifier = Modifier.fillMaxSize())

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = PurpleGlow
            )
        } else if (uiState.galaxy != null) {
            VisitGalaxyContent(
                galaxy = uiState.galaxy!!,
                visitElements = uiState.elements,
                onReactionDrop = { viewModel.dropReaction(it) },
                onBack = onBack
            )
        } else {
            // Error state
            Text(
                text = "Galaxy not found or inaccessible",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Back", tint = Color.White)
            }
        }
    }
}

@Composable
fun VisitGalaxyContent(
    galaxy: PublicGalaxy,
    visitElements: List<GalaxyElement>,
    onReactionDrop: (String) -> Unit,
    onBack: () -> Unit
) {
    val entryScale = remember { Animatable(0.2f) }
    val entryAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { entryScale.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
        launch { entryAlpha.animateTo(1f, tween(400)) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = entryScale.value
                scaleY = entryScale.value
                alpha = entryAlpha.value
            }
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 56.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = "Visiting",
                    style = MaterialTheme.typography.labelSmall,
                    color = StarGray,
                    letterSpacing = 2.sp
                )
                Text(
                    text = galaxy.galaxyName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                FollowButton(
                    targetUserId = galaxy.userId,
                    targetName = galaxy.ownerName
                )
                
                Spacer(Modifier.width(12.dp))
                
                IconButton(
                    onClick = onBack,
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Leave galaxy",
                        tint = Color.White
                    )
                }
            }
        }

        GalaxyCanvas(
            elements = visitElements,
            isReadOnly = true,
            onElementTap = { /* show element detail */ },
            onElementDrag = { _, _, _ -> }
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 130.dp)
                .drawBehind {
                    drawRoundRect(
                        color = NebulaPurple.copy(0.5f),
                        cornerRadius = CornerRadius(16.dp.toPx())
                    )
                }
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Visitor Mode",
                style = MaterialTheme.typography.labelSmall,
                color = PurpleGlow,
                letterSpacing = 1.sp
            )
        }

        ReactionPicker(
            onReactionSelected = onReactionDrop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp)
        )
    }
}

@Composable
fun ReactionPicker(
    onReactionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val reactions = listOf("✨", "🌌", "🔥", "💫", "🪐", "⚡")
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visible = isExpanded,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .drawBehind {
                        drawRoundRect(
                            color = Color(0xCC050714),
                            cornerRadius = CornerRadius(32.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color(0x33FFFFFF),
                            cornerRadius = CornerRadius(32.dp.toPx()),
                            style = Stroke(1.dp.toPx())
                        )
                    }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                reactions.forEach { emoji ->
                    Text(
                        text = emoji,
                        fontSize = 28.sp,
                        modifier = Modifier
                            .clickable {
                                onReactionSelected(emoji)
                                isExpanded = false
                            }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .size(52.dp)
                .drawBehind {
                    drawCircle(color = NebulaPurple.copy(0.5f))
                    drawCircle(
                        color = PurpleGlow.copy(0.4f),
                        style = Stroke(1.5.dp.toPx())
                    )
                }
                .clickable { isExpanded = !isExpanded },
            contentAlignment = Alignment.Center
        ) {
            Text(text = if (isExpanded) "✕" else "✨", fontSize = 22.sp, color = Color.White)
        }
        Text(
            text = if (isExpanded) "Cancel" else "React",
            style = MaterialTheme.typography.labelSmall,
            color = StarGray,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
