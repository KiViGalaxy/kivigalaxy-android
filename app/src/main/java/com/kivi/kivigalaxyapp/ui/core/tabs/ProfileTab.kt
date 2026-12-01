package com.kivi.kivigalaxyapp.ui.core.tabs

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.data.model.UserProfile
import com.kivi.kivigalaxyapp.ui.core.CoreViewModel
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.profile.components.*
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ProfileTab(
    profile: UserProfile,
    avatarConfig: AvatarConfig?,
    posts: List<CosmicPost>,
    onAddPost: () -> Unit,
    onEditProfile: () -> Unit,
    viewModel: CoreViewModel = hiltViewModel()
) {
    Box(modifier = Modifier.fillMaxSize()) {
        HyperSpaceBackground(Modifier.fillMaxSize())

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight
            val cx = w / 2
            val cy = h * 0.42f

            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 1..3) {
                    val rx = size.width * (0.22f + i * 0.12f)
                    val ry = rx * 0.35f
                    drawOval(
                        color = CyberCyan.copy(alpha = 0.06f),
                        topLeft = Offset(size.width / 2f - rx, size.height * 0.42f - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(
                            width = 0.8.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
                        )
                    )
                }
            }

            ProfileOrb(
                profile = profile,
                avatarConfig = avatarConfig,
                onEdit = onEditProfile,
                modifier = Modifier
                    .size(110.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = (cy - 55.dp))
            )

            MoodStar(
                emoji = profile.moodEmoji,
                color = Color(profile.moodColor),
                modifier = Modifier
                    .size(52.dp)
                    .offset(
                        x = cx - 130.dp,
                        y = cy - 80.dp
                    )
            )

            if (profile.bio.isNotEmpty()) {
                BioNebula(
                    bio = profile.bio,
                    modifier = Modifier
                        .widthIn(max = 180.dp)
                        .offset(x = cx + 30.dp, y = cy - 120.dp)
                )
            }

            StatConstellation(
                energyPoints = profile.energyPoints,
                followerCount = profile.followerCount,
                postCount = profile.postCount,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 52.dp)
                    .fillMaxWidth()
            )

            posts.forEachIndexed { index, post ->
                val angle = post.orbitalAngle + (index * (360f / posts.size.coerceAtLeast(1)))
                val orbitRadius = w.value * (0.28f + post.orbitalDistance * 0.18f)
                
                val infiniteTransition = rememberInfiniteTransition(label = "orbit_$index")
                val orbitProgress by infiniteTransition.animateFloat(
                    initialValue = 0f, targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        tween((18000 + index * 3000), easing = LinearEasing),
                        RepeatMode.Restart
                    ), label = "orb_$index"
                )

                val animatedAngle = angle + orbitProgress
                val animX = cx.value + orbitRadius *
                    cos(Math.toRadians(animatedAngle.toDouble())).toFloat()
                val animY = cy.value + orbitRadius * 0.38f *
                    sin(Math.toRadians(animatedAngle.toDouble())).toFloat()

                // Note: We need a PostPlanet that accepts CosmicPost
                PostPlanet(
                    post = post,
                    modifier = Modifier.offset(
                        x = (animX - 30).dp,
                        y = (animY - 30).dp
                    ),
                    onClick = { viewModel.onPostSelected(post) }
                )
            }

            GlowButton(
                text = "+ Add to Galaxy",
                onClick = onAddPost,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 100.dp)
                    .fillMaxWidth(0.6f)
            )
        }
    }
}
