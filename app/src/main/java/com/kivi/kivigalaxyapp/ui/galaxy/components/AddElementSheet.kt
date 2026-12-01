package com.kivi.kivigalaxyapp.ui.galaxy.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.data.model.ElementType
import com.kivi.kivigalaxyapp.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AddElementSheet(
    onDismiss: () -> Unit,
    onElementChosen: (ElementType) -> Unit
) {
    val sheetAlpha = remember { Animatable(0f) }
    val sheetOffset = remember { Animatable(300f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        launch { sheetAlpha.animateTo(1f, tween(300)) }
        launch { sheetOffset.animateTo(0f, spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        )) }
    }

    // Dismiss on back
    BackHandler { onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind { drawRect(Color(0x88000000)) }
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer {
                    alpha = sheetAlpha.value
                    translationY = sheetOffset.value
                }
                .fillMaxWidth()
                .drawBehind {
                    drawRoundRect(
                        color = Color(0xDD050714),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0x33FFFFFF),
                        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                .clickable(enabled = false, onClick = {})   // prevent dismiss when tapping sheet
                .padding(top = 24.dp, bottom = 48.dp, start = 24.dp, end = 24.dp)
        ) {
            // Handle bar
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color(0x55FFFFFF), RoundedCornerShape(2.dp))
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Create in Your Galaxy",
                style = KiviTypography.headlineMedium,
                color = StarWhite,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Grid of element type orbs including MEDIA
            val elementTypes = listOf(
                ElementType.MEDIA, // Featured first for "Snapchat/Insta" vibe
                ElementType.THOUGHT,
                ElementType.MEMORY,
                ElementType.IDEA,
                ElementType.LINK
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3), // Changed to 3 for better layout with 5 items
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.height(280.dp)
            ) {
                items(elementTypes) { type ->
                    ElementTypeOrb(
                        type = type,
                        onClick = {
                            onElementChosen(type)
                            onDismiss()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Launch button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .drawBehind {
                        drawRoundRect(
                            color = Color(0xFF050714),
                            cornerRadius = CornerRadius(28.dp.toPx())
                        )
                        // Glow border layers
                        drawRoundRect(
                            color = CyberCyan.copy(alpha = 0.6f),
                            cornerRadius = CornerRadius(28.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawRoundRect(
                            color = CyberCyan.copy(alpha = 0.2f),
                            cornerRadius = CornerRadius(28.dp.toPx()),
                            style = Stroke(width = 5.dp.toPx())
                        )
                    }
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Launch into Orbit",
                    style = KiviTypography.titleLarge,
                    color = CyberCyan
                )
            }
        }
    }
}

@Composable
fun ElementTypeOrb(type: ElementType, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "orb_scale"
    )

    Column(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Orb sphere
        Box(
            modifier = Modifier
                .size(80.dp) // Slightly smaller for 3-column grid
                .drawBehind {
                    // Sphere shading — light source top-left
                    drawCircle(brush = Brush.radialGradient(
                        colors = listOf(
                            type.glowColor.copy(alpha = 0.7f),
                            type.color,
                            Color(0xFF050714)
                        ),
                        center = Offset(size.width * 0.35f, size.height * 0.3f),
                        radius = size.minDimension * 0.8f
                    ))
                    // Highlight
                    drawCircle(
                        color = Color.White.copy(alpha = 0.18f),
                        radius = size.minDimension * 0.18f,
                        center = Offset(size.width * 0.3f, size.height * 0.28f)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = type.icon,
                contentDescription = type.label,
                tint = StarWhite,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = type.label,
            style = KiviTypography.labelMedium,
            color = StarWhiteSoft
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF050714)
@Composable
fun AddElementSheetPreview() {
    AddElementSheet(onDismiss = {}, onElementChosen = {})
}
