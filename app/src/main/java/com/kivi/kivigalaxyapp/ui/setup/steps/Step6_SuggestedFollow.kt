package com.kivi.kivigalaxyapp.ui.setup.steps

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.setup.ProfileSetupViewModel
import com.kivi.kivigalaxyapp.ui.setup.SetupUiState

@Composable
fun Step6_SuggestedFollow(viewModel: ProfileSetupViewModel, uiState: SetupUiState) {
    LaunchedEffect(Unit) { viewModel.loadSuggestions() }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Text("Suggested by your interests",
            fontSize = 12.sp, color = Color.White.copy(0.45f))

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)) {
            items(uiState.suggestedUsers, key = { it.userId }) { user ->
                SuggestedGalaxyRow(
                    user       = user,
                    isFollowed = user.userId in uiState.followedDuringSetup,
                    onFollow   = { viewModel.followDuringSetup(user.userId) },
                    onUnfollow = { viewModel.unfollowDuringSetup(user.userId) }
                )
            }
        }

        Text("${uiState.followedDuringSetup.size} galaxies entered orbit",
            fontSize = 12.sp, color = Color(0xFF00E5FF).copy(0.7f),
            modifier = Modifier.padding(vertical = 12.dp)
                .align(Alignment.CenterHorizontally))
    }
}

@Composable
fun SuggestedGalaxyRow(
    user: PublicGalaxy, isFollowed: Boolean,
    onFollow: () -> Unit, onUnfollow: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .drawBehind {
                drawRoundRect(Color(0x15FFFFFF), cornerRadius = CornerRadius(16.dp.toPx()))
                drawRoundRect(Color(0x25FFFFFF), cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(0.5.dp.toPx()))
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mini galaxy planet orb
        Box(modifier = Modifier.size(46.dp).drawBehind {
            drawCircle(Brush.radialGradient(
                listOf(Color(0xFF7B2FFF).copy(0.8f), Color(0xFF050714)),
                Offset(size.width*0.35f, size.height*0.3f), size.minDimension*0.8f))
            drawCircle(Color(0xFF00E5FF).copy(0.3f), style = Stroke(1.dp.toPx()))
        }, contentAlignment = Alignment.Center) {
            if (user.avatarUrl != null)
                AsyncImage(model = user.avatarUrl, contentDescription = null,
                    modifier = Modifier.fillMaxSize(0.75f).clip(CircleShape),
                    contentScale = ContentScale.Crop)
            else Text(user.ownerName.take(1).uppercase(),
                color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
        }

        Column(Modifier.weight(1f)) {
            Text(user.ownerName, style = MaterialTheme.typography.titleLarge,
                color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(user.galaxyName, fontSize = 12.sp, color = Color(0xFF00E5FF).copy(0.7f))
            Text("${user.energyPoints}pt · ${user.vibe}",
                fontSize = 11.sp, color = Color.White.copy(0.4f))
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .drawBehind {
                    if (isFollowed)
                        drawRoundRect(Color(0xFF7B2FFF).copy(0.4f),
                            cornerRadius = CornerRadius(20.dp.toPx()))
                    drawRoundRect(
                        if (isFollowed) Color(0xFF7B2FFF) else Color(0xFF00E5FF),
                        cornerRadius = CornerRadius(20.dp.toPx()),
                        style = Stroke(1.dp.toPx()))
                }
                .clickable { if (isFollowed) onUnfollow() else onFollow() }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(if (isFollowed) "Orbiting ✓" else "Enter Orbit",
                fontSize = 12.sp,
                color = if (isFollowed) Color(0xFFE0AAFF) else Color(0xFF00E5FF),
                fontWeight = FontWeight.Medium)
        }
    }
}
