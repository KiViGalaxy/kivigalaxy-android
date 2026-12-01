package com.kivi.kivigalaxyapp.ui.explore.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.data.model.visualScale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpaceCanvas(
    galaxies: List<PublicGalaxy>,
    onGalaxyTap: (PublicGalaxy) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "space")
    val density = LocalDensity.current

    // Panning state
    var offset by remember { mutableStateOf(Offset.Zero) }

    // Virtual world size (much larger than screen)
    val worldSize = 3000f // pixels

    val positions = remember(galaxies) {
        galaxies.map { galaxy ->
            val hash = galaxy.userId.hashCode()
            // Spread galaxies over a much larger virtual area
            val angle = (abs(hash) % 360).toFloat()
            // radiusRatio now goes up to 1.5 to spread outside screen
            val radiusRatio = 0.1f + (abs(hash / 360) % 200) / 100f // 0.1 to 2.1
            
            // Initial position relative to center of virtual world
            val x = (worldSize / 2f) + (worldSize * 0.4f * radiusRatio * cos(Math.toRadians(angle.toDouble())).toFloat())
            val y = (worldSize / 2f) + (worldSize * 0.4f * radiusRatio * sin(Math.toRadians(angle.toDouble())).toFloat())
            
            GalaxyPosition(
                virtualX = x,
                virtualY = y,
                driftPhase = (abs(hash) % 1000) / 1000f,
                driftSpeed = 4000 + (abs(hash) % 3000)
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, _, _ ->
                    offset += pan
                }
            }
    ) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }

        // Adjust initial offset to center of world
        LaunchedEffect(Unit) {
            offset = Offset(
                x = screenWidthPx / 2f - worldSize / 2f,
                y = screenHeightPx / 2f - worldSize / 2f
            )
        }

        galaxies.forEachIndexed { index, galaxy ->
            val pos = positions.getOrNull(index) ?: return@forEachIndexed

            val driftY by infiniteTransition.animateFloat(
                initialValue = -12f,
                targetValue = 12f,
                animationSpec = infiniteRepeatable(
                    tween(pos.driftSpeed, easing = FastOutSlowInEasing),
                    RepeatMode.Reverse,
                    initialStartOffset = StartOffset((pos.driftPhase * pos.driftSpeed).toInt())
                ),
                label = "drift_${galaxy.userId}"
            )

            val driftX by infiniteTransition.animateFloat(
                initialValue = -6f,
                targetValue = 6f,
                animationSpec = infiniteRepeatable(
                    tween((pos.driftSpeed * 1.5f).toInt(), easing = FastOutSlowInEasing),
                    RepeatMode.Reverse,
                    initialStartOffset = StartOffset((pos.driftPhase * pos.driftSpeed * 0.7f).toInt())
                ),
                label = "driftX_${galaxy.userId}"
            )

            // Calculate screen position
            val finalX = pos.virtualX + offset.x + driftX
            val finalY = pos.virtualY + offset.y + driftY

            // Only render if roughly within screen bounds (culling for performance)
            if (finalX > -200 && finalX < screenWidthPx + 200 &&
                finalY > -200 && finalY < screenHeightPx + 200) {
                
                key(galaxy.userId) {
                    FloatingGalaxyCard(
                        galaxy = galaxy,
                        onTap = { onGalaxyTap(galaxy) },
                        modifier = Modifier
                            .offset(
                                x = with(density) { finalX.toDp() - 60.dp },
                                y = with(density) { finalY.toDp() - 60.dp }
                            )
                            .graphicsLayer {
                                scaleX = galaxy.visualScale
                                scaleY = galaxy.visualScale
                            }
                    )
                }
            }
        }
    }
}

data class GalaxyPosition(
    val virtualX: Float,
    val virtualY: Float,
    val driftPhase: Float,
    val driftSpeed: Int
)
