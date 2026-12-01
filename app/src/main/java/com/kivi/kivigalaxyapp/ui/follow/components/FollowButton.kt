package com.kivi.kivigalaxyapp.ui.follow.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.data.model.FollowStatus
import com.kivi.kivigalaxyapp.ui.follow.FollowViewModel
import com.kivi.kivigalaxyapp.ui.theme.CosmicMagenta
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple
import com.kivi.kivigalaxyapp.ui.theme.PurpleGlow

@Composable
fun FollowButton(
    targetUserId: String,
    targetName: String = "",
    followViewModel: FollowViewModel = hiltViewModel(),
    onMutualFollow: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val status by followViewModel.observeStatus(targetUserId).collectAsStateWithLifecycle()
    val isLoading by followViewModel.isLoading.collectAsStateWithLifecycle()

    // Listen for mutual event
    LaunchedEffect(Unit) {
        followViewModel.mutualEvent.collect { id ->
            if (id == targetUserId) onMutualFollow?.invoke()
        }
    }

    // Visual config per status
    data class BtnStyle(
        val label: String, val bg: Color,
        val text: Color, val border: Color
    )
    val style = when (status) {
        FollowStatus.NONE -> BtnStyle("Enter Orbit", Color.Transparent, CyberCyan, CyberCyan)
        FollowStatus.FOLLOWING -> BtnStyle("Orbiting \u2713", NebulaPurple.copy(.30f), PurpleGlow, NebulaPurple)
        FollowStatus.FOLLOWER -> BtnStyle("Orbit Back", CyberCyan.copy(.18f), CyberCyan, CyberCyan)
        FollowStatus.MUTUAL -> BtnStyle("Shared Galaxy \u2726", NebulaPurple.copy(.55f), Color(0xFFE0AAFF), CosmicMagenta)
    }

    val pressScale by animateFloatAsState(
        if (isLoading) 0.94f else 1f,
        spring(Spring.DampingRatioMediumBouncy), label = "btn_s"
    )

    val mutualPulse by if (status == FollowStatus.MUTUAL)
        rememberInfiniteTransition("mp").animateFloat(
            1f, 1.05f,
            infiniteRepeatable(tween(1400), RepeatMode.Reverse), "mp"
        )
    else remember { mutableStateOf(1f) }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale * mutualPulse
                scaleY = pressScale * mutualPulse
            }
            .clip(RoundedCornerShape(24.dp))
            .drawBehind {
                drawRoundRect(style.bg, cornerRadius = CornerRadius(24.dp.toPx()))
                drawRoundRect(
                    style.border,
                    cornerRadius = CornerRadius(24.dp.toPx()),
                    style = Stroke(1.5.dp.toPx())
                )
                if (status == FollowStatus.MUTUAL) {
                    drawRoundRect(
                        CosmicMagenta.copy(.12f),
                        cornerRadius = CornerRadius(24.dp.toPx()),
                        style = Stroke(4.dp.toPx())
                    )
                }
            }
            .clickable(enabled = !isLoading) {
                if (status == FollowStatus.NONE || status == FollowStatus.FOLLOWER)
                    followViewModel.follow(targetUserId)
                else followViewModel.unfollow(targetUserId)
            }
            .padding(horizontal = 22.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = CyberCyan,
                modifier = Modifier.size(15.dp),
                strokeWidth = 1.8.dp
            )
        } else {
            Text(
                text = style.label,
                style = MaterialTheme.typography.labelSmall,
                color = style.text,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
