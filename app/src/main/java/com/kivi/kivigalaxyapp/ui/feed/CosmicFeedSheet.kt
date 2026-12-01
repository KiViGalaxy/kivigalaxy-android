package com.kivi.kivigalaxyapp.ui.feed

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.ui.feed.components.PostPlanetCard
import com.kivi.kivigalaxyapp.ui.feed.components.PulseSignalRow
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.DeepSpace
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CosmicFeedSheet(
    posts           : List<CosmicPost>,
    pulses          : List<CosmicPost>,
    currentUserId   : String,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onReact         : (CosmicPost, String) -> Unit,
    onComment       : (CosmicPost) -> Unit,
    onRepost        : (CosmicPost) -> Unit,
    onShare         : (CosmicPost) -> Unit,
    onMore          : (CosmicPost) -> Unit,
    onPostTap       : (CosmicPost) -> Unit,
    onAuthorTap     : (String) -> Unit,
    onPulseTap      : (CosmicPost) -> Unit,
    onImageTap      : (String, String) -> Unit,
    onAddPulse      : () -> Unit,
    onAddPost       : () -> Unit,
    onBack          : () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(Color(0xF5050714))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Handle bar
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color(0x33FFFFFF), RoundedCornerShape(2.dp))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = StarWhite
                    )
                }
                
                Text(
                    text = "Cosmic Feed",
                    style = MaterialTheme.typography.headlineSmall,
                    color = StarWhite,
                    fontFamily = OrbitronFamily,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 0.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Horizontal Stories (Pulse Signals)
                item {
                    PulseSignalRow(
                        pulses = pulses,
                        onPulseTap = onPulseTap,
                        onAddPulse = onAddPulse,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                item {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                        color = Color.White.copy(0.1f)
                    )
                }

                items(posts, key = { it.id }) { post ->
                    PostPlanetCard(
                        post = post,
                        currentUserId = currentUserId,
                        myReaction = null, // In real app, check if user reacted
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onReact = { emoji -> onReact(post, emoji) },
                        onComment = { onComment(post) },
                        onRepost = { onRepost(post) },
                        onShare = { onShare(post) },
                        onMore = { onMore(post) },
                        onAuthorTap = { onAuthorTap(post.authorId) },
                        onImageTap = { url -> onImageTap(url, post.id) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .clickable { onPostTap(post) }
                    )
                }
            }
        }

        // Floating Action Button for adding posts
        FloatingActionButton(
            onClick = onAddPost,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 32.dp, end = 24.dp),
            containerColor = CyberCyan,
            contentColor = DeepSpace,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Transmission")
        }
    }
}
