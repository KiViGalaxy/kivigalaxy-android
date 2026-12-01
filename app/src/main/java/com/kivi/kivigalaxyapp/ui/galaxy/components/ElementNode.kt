package com.kivi.kivigalaxyapp.ui.galaxy.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.ElementType
import com.kivi.kivigalaxyapp.data.model.GalaxyElement
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun ElementNode(
    element: GalaxyElement,
    onTap: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "node_${element.id}")

    // Unique bob offset per element based on id hash
    val bobPhase = remember { (element.id.hashCode() % 1000) / 1000f }
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2200 + (element.id.hashCode() % 800),
                easing = FastOutSlowInEasing,
                delayMillis = (bobPhase * 1000).toInt()
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    Box(
        modifier = modifier
            .offset(y = bobOffset.dp)
            .pointerInput(element.id) {
                detectTapGestures(onTap = { onTap() })
            }
            .pointerInput(element.id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        when (element.type) {
            ElementType.THOUGHT -> ThoughtNode(element)
            ElementType.MEMORY -> MemoryNode(element)
            ElementType.IDEA -> IdeaNode(element)
            ElementType.LINK -> LinkNode(element)
            ElementType.MEDIA -> MediaNode(element)
        }
    }
}

@Composable
fun ThoughtNode(element: GalaxyElement) {
    Box(
        modifier = Modifier
            .widthIn(min = 80.dp, max = 160.dp)
            .drawBehind {
                drawRoundRect(
                    color = Color(0x33FFFFFF),
                    cornerRadius = CornerRadius(20.dp.toPx())
                )
                drawRoundRect(
                    color = NebulaPurple.copy(alpha = 0.4f),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = element.title,
            style = KiviTypography.bodyMedium,
            color = StarWhite,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MemoryNode(element: GalaxyElement) {
    val tilt = remember { (-5..5).random().toFloat() }
    Box(
        modifier = Modifier
            .size(width = 90.dp, height = 70.dp)
            .graphicsLayer { rotationZ = tilt }
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, CyberCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
    ) {
        if (element.mediaUrl != null) {
            AsyncImage(
                model = element.mediaUrl,
                contentDescription = element.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A1A3E)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = CyberCyan.copy(alpha = 0.5f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun IdeaNode(element: GalaxyElement) {
    val infiniteTransition = rememberInfiniteTransition(label = "idea_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ), label = "idea_alpha"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .drawBehind {
                    drawCircle(
                        color = CyanSoft.copy(alpha = glowAlpha * 0.3f),
                        radius = size.minDimension * 0.65f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(CyanSoft, NebulaPurple),
                            radius = size.minDimension / 2f
                        )
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.2f),
                        radius = size.minDimension * 0.2f,
                        center = Offset(size.width * 0.35f, size.height * 0.3f)
                    )
                }
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .drawBehind {
                    drawRoundRect(
                        color = Color(0x55000000),
                        cornerRadius = CornerRadius(12.dp.toPx())
                    )
                }
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = element.title,
                style = KiviTypography.labelSmall,
                color = StarWhiteSoft,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LinkNode(element: GalaxyElement) {
    // Implementing LinkNode based on description: Purple with ring/saturn-ring visual
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .drawBehind {
                    // Orb
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NebulaPurple, CosmicMagenta),
                            radius = size.minDimension / 2f
                        )
                    )
                    // Saturn ring
                    drawOval(
                        color = CosmicMagenta.copy(alpha = 0.6f),
                        topLeft = Offset(-size.width * 0.1f, size.height * 0.4f),
                        size = androidx.compose.ui.geometry.Size(size.width * 1.2f, size.height * 0.2f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .drawBehind {
                    drawRoundRect(
                        color = Color(0x55000000),
                        cornerRadius = CornerRadius(12.dp.toPx())
                    )
                }
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = element.title,
                style = KiviTypography.labelSmall,
                color = StarWhiteSoft,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MediaNode(element: GalaxyElement) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF2D0A3E)),
        contentAlignment = Alignment.Center
    ) {
        if (element.mediaUrl != null) {
            AsyncImage(
                model = element.mediaUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x44000000))
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .drawBehind {
                    drawCircle(color = PurpleVibrant.copy(alpha = 0.9f))
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = StarWhite,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF050714)
@Composable
fun ElementNodesPreview() {
    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        ThoughtNode(GalaxyElement(title = "My first thought"))
        MemoryNode(GalaxyElement(title = "Vacation"))
        IdeaNode(GalaxyElement(title = "New Project"))
        LinkNode(GalaxyElement(title = "Reference"))
        MediaNode(GalaxyElement(title = "Video"))
    }
}
