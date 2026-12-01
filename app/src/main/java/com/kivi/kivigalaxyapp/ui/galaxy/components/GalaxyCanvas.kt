package com.kivi.kivigalaxyapp.ui.galaxy.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.data.model.FeedItem
import com.kivi.kivigalaxyapp.data.model.GalaxyElement
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.data.model.Signal
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple
import kotlinx.coroutines.launch
import kotlin.math.*
import kotlin.random.Random

/**
 * Principal Meta-Standard Galaxy Canvas
 * Implements High-Inertia Physics, Global Illumination, Particle Systems, 
 * and Shared Element Navigation Keys.
 */
@Composable
fun GalaxyCanvas(
    elements: List<GalaxyElement>,
    modifier: Modifier = Modifier,
    reactions: List<Signal> = emptyList(),
    onElementTap: (GalaxyElement) -> Unit = {},
    onElementDrag: (String, Float, Float) -> Unit = { _, _, _ -> },
    isReadOnly: Boolean = false,
    feedItems: List<FeedItem> = emptyList(),
    mutualMembers: List<PublicGalaxy> = emptyList(),
    ownerAvatarUrl: String? = null,
    onFeedItemTap: (FeedItem) -> Unit = {},
    onMutualMemberTap: (PublicGalaxy) -> Unit = {},
    onSignalAction: (String) -> Unit = {},
    onMessageAction: (String) -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    
    // Premium Physics State
    var rawScale by remember { mutableFloatStateOf(1f) }
    val animOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val velocityTracker = remember { VelocityTracker() }

    // Navigation & Interaction State
    var activeMenuId by remember { mutableStateOf<String?>(null) }
    
    // Presence Animation
    val presenceTransition = rememberInfiniteTransition(label = "presence")
    val pulseAlpha by presenceTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "pulse"
    )

    val animatedScale by animateFloatAsState(
        targetValue = rawScale.coerceIn(0.22f, 3.8f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "elastic_zoom"
    )

    val transformState = rememberTransformableState { zoomChange, _, _ ->
        rawScale *= zoomChange
        if (abs(zoomChange - 1f) > 0.01f) activeMenuId = null
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF010208))
            .transformable(state = transformState)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { 
                        velocityTracker.resetTracking()
                        activeMenuId = null 
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        scope.launch { animOffset.snapTo(animOffset.value + dragAmount) }
                    },
                    onDragEnd = {
                        val velocity = velocityTracker.calculateVelocity()
                        scope.launch {
                            animOffset.animateDecay(
                                initialVelocity = Offset(velocity.x, velocity.y),
                                animationSpec = exponentialDecay(frictionMultiplier = 1.05f)
                            )
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { activeMenuId = null },
                    onDoubleTap = {
                        scope.launch {
                            launch { animOffset.animateTo(Offset.Zero, spring(stiffness = Spring.StiffnessLow)) }
                            launch { rawScale = 1f }
                        }
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )
            }
    ) {
        val width = maxWidth
        val height = maxHeight

        // Layer 0: Background with deep parallax
        HyperSpaceBackground(
            modifier = Modifier.fillMaxSize(),
            offset = animOffset.value * 0.08f
        )

        // Layer 1: Ambient Particle System (Space Dust)
        CosmicParticleSystem(panOffset = animOffset.value, zoom = animatedScale)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = animOffset.value.x
                    translationY = animOffset.value.y
                    scaleX = animatedScale
                    scaleY = animatedScale
                }
        ) {
            // Layer 2: Constellations
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midX = size.width / 2f
                val midY = size.height / 2f
                mutualMembers.forEachIndexed { i, _ ->
                    val angle = i * (PI * (3.0 - sqrt(5.0)))
                    val radius = if (i < 8) 0.18f + (i * 0.04f) else 4.0f + (i * 1.0f)
                    if (radius < 3.0f) {
                        val mx = midX + (radius * size.width * cos(angle).toFloat())
                        val my = midY + (radius * size.width * sin(angle).toFloat())
                        drawLine(
                            brush = Brush.linearGradient(listOf(CyberCyan.copy(0.15f), Color.Transparent)),
                            start = Offset(midX, midY), end = Offset(mx, my),
                            strokeWidth = 0.8.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 50f))
                        )
                    }
                }
            }

            // Layer 3: Central Sun
            CentralOrb(
                avatarUrl = ownerAvatarUrl,
                modifier = Modifier.size(170.dp).align(Alignment.Center)
                    .drawBehind {
                        drawCircle(Brush.radialGradient(listOf(CyberCyan.copy(0.1f), Color.Transparent), center = center, radius = size.width * 2.8f))
                    }
            )

            // Layer 4: Mutuals
            mutualMembers.forEachIndexed { i, member ->
                val angle = i * (PI * (3.0 - sqrt(5.0)))
                val radius = if (i < 8) 0.22f + (i * 0.05f) else 5.0f + (i * 1.8f)
                val mx = 0.5f + radius * cos(angle).toFloat()
                val my = 0.5f + radius * sin(angle).toFloat()
                
                Box(
                    modifier = Modifier.offset(
                        x = (mx * width.value - 30).dp,
                        y = (my * height.value - 30).dp
                    ).graphicsLayer {
                        val dScale = (1.5f / (1f + radius)).coerceIn(0.5f, 1.3f)
                        scaleX = dScale
                        scaleY = dScale
                        alpha = (1.3f - (radius * 0.1f)).coerceIn(0.15f, 1f)
                    }.drawWithContent {
                        // Global Illumination: Dynamic Shadowing
                        drawContent()
                        val angleToSun = atan2(-(my - 0.5f), -(mx - 0.5f))
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                                center = Offset(size.width / 2f + cos(angleToSun) * (size.width * 0.48f), size.height / 2f + sin(angleToSun) * (size.height * 0.48f)),
                                radius = size.width * 0.85f
                            )
                        )
                    }
                    .pointerInput(member.userId) {
                        detectTapGestures(
                            onTap = { onMutualMemberTap(member) },
                            onLongPress = { 
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                activeMenuId = member.userId 
                            }
                        )
                    }
                ) {
                    // Live Presence Pulse
                    if (member.isOnline) {
                        Box(
                            modifier = Modifier.size(70.dp).align(Alignment.Center)
                                .drawBehind {
                                    drawCircle(
                                        color = CyberCyan.copy(alpha = pulseAlpha * 0.5f),
                                        radius = size.width * 0.6f,
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                }
                        )
                    }

                    MutualMemberOrb(member = member, onTap = { onMutualMemberTap(member) })
                    
                    if (activeMenuId == member.userId) {
                        SatelliteActionMenu(
                            modifier = Modifier.align(Alignment.Center),
                            onAction = { action ->
                                activeMenuId = null
                                when(action) {
                                    "Profile" -> onMutualMemberTap(member)
                                    "Signal" -> onSignalAction(member.userId)
                                    "Message" -> onMessageAction(member.userId)
                                }
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        )
                    }
                }
            }

            // Layer 5: Feed Planets
            feedItems.forEach { item ->
                val dist = sqrt((item.positionX - 0.5).pow(2.0) + (item.positionY - 0.5).pow(2.0)).toFloat()
                
                Box(
                    modifier = Modifier.offset(
                        x = (item.positionX * width.value - 35).dp,
                        y = (item.positionY * height.value - 35).dp
                    ).graphicsLayer {
                        val atmosphericAlpha = (3.8f / (dist + 1.8f)).coerceIn(0.1f, 1f)
                        alpha = atmosphericAlpha
                        val sFactor = (1.5f / (1f + dist * 0.18f)).coerceIn(0.3f, 1.4f)
                        scaleX = sFactor
                        scaleY = sFactor
                    }.drawWithContent {
                        drawContent()
                        val angleToSun = atan2(-(item.positionY - 0.5f), -(item.positionX - 0.5f))
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                                center = Offset(size.width / 2f + cos(angleToSun) * (size.width * 0.46f), size.height / 2f + sin(angleToSun) * (size.height * 0.46f)),
                                radius = size.width * 0.9f
                            )
                        )
                    }
                    .pointerInput(item.id) {
                        detectTapGestures(
                            onTap = { onFeedItemTap(item) },
                            onLongPress = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                activeMenuId = item.id
                            }
                        )
                    }
                ) {
                    FeedItemNode(item = item, onTap = { onFeedItemTap(item) })
                    
                    if (activeMenuId == item.id) {
                        SatelliteActionMenu(
                            modifier = Modifier.align(Alignment.Center),
                            onAction = { action ->
                                activeMenuId = null
                                when(action) {
                                    "Profile" -> onFeedItemTap(item)
                                    "Signal" -> onSignalAction(item.authorId)
                                    "Message" -> onMessageAction(item.authorId)
                                }
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Principal-Grade Ambient Particle Engine
 */
@Composable
fun CosmicParticleSystem(panOffset: Offset, zoom: Float) {
    val particles = remember { List(40) { Particle() } }
    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing)),
        label = "time"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { p ->
            val x = (p.x * size.width + panOffset.x * p.parallax) % size.width
            val y = (p.y * size.height + panOffset.y * p.parallax) % size.height
            val alpha = (0.1f + 0.2f * sin(time * 2 * PI.toFloat() + p.seed)).coerceIn(0f, 1f)
            
            drawCircle(
                color = Color.White.copy(alpha = alpha * (zoom / 2f).coerceAtMost(1f)),
                radius = p.size.dp.toPx(),
                center = Offset(if (x < 0) x + size.width else x, if (y < 0) y + size.height else y)
            )
        }
    }
}

private class Particle {
    val x = Random.nextFloat()
    val y = Random.nextFloat()
    val size = Random.nextFloat() * 1.5f + 0.5f
    val parallax = Random.nextFloat() * 0.05f + 0.02f
    val seed = Random.nextFloat() * PI.toFloat()
}

@Composable
fun SatelliteActionMenu(
    modifier: Modifier = Modifier,
    onAction: (String) -> Unit
) {
    val transition = rememberInfiniteTransition(label = "satellite_rotation")
    val angleOffset by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing)),
        label = "rotation"
    )

    val actions = listOf("Signal", "Message", "Profile")
    val colors = listOf(CyberCyan, NebulaPurple, Color(0xFFFFD700))

    Box(modifier = modifier.size(0.dp)) {
        actions.forEachIndexed { index, action ->
            val angle = (index * (360f / actions.size) + angleOffset) * (PI / 180f).toFloat()
            val radius = 70.dp
            
            var isVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { isVisible = true }

            AnimatedVisibility(
                visible = isVisible,
                enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(),
                modifier = Modifier.offset(x = (radius.value * cos(angle)).dp, y = (radius.value * sin(angle)).dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color(0xFF0A0E2A).copy(0.95f), CircleShape)
                        .border(1.5.dp, colors[index].copy(0.8f), CircleShape)
                        .clickable { onAction(action) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when(action) {
                            "Signal" -> "✨"
                            "Message" -> "💬"
                            else -> "👤"
                        },
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
