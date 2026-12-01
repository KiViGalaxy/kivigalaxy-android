package com.kivi.kivigalaxyapp.ui.profile.social

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.auth.components.CosmicTextField
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun FollowListScreen(
    userId    : String,
    mode      : FollowListMode,
    viewModel : FollowListViewModel = hiltViewModel(),
    onUserTap : (String) -> Unit,
    onBack    : () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(userId, mode) { 
        viewModel.load(userId, mode) 
    }

    Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
        HyperSpaceBackground(intensity = 0.4f)

        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind { drawRect(Color(0xEE050714)) }
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = StarWhite)
                    }
                    Column {
                        Text(
                            if (uiState.currentMode == FollowListMode.FOLLOWERS)
                                "Orbiting You" else "You're Orbiting",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp, color = StarWhite
                        )
                        Text(
                            "${uiState.users.size} galaxies",
                            fontSize = 11.sp, color = StarGray
                        )
                    }
                }
            }

            // Search bar
            CosmicTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.search(it) },
                label = "Search galaxies...",
                icon  = "🔭",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Tabs — only on own profile
            if (uiState.isOwnProfile) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        FollowListMode.FOLLOWERS to "Orbiting You",
                        FollowListMode.FOLLOWING to "You Orbit"
                    ).forEach { (tabMode, label) ->
                        val isActive = uiState.currentMode == tabMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .drawBehind {
                                    if (isActive) {
                                        drawRoundRect(CyberCyan.copy(0.15f),
                                            cornerRadius = CornerRadius(18.dp.toPx()))
                                        drawRoundRect(CyberCyan.copy(0.5f),
                                            cornerRadius = CornerRadius(18.dp.toPx()),
                                            style = Stroke(1.dp.toPx()))
                                    } else {
                                        drawRoundRect(Color(0x15FFFFFF),
                                            cornerRadius = CornerRadius(18.dp.toPx()))
                                    }
                                }
                                .clickable { viewModel.switchMode(tabMode) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, fontSize = 13.sp,
                                color = if (isActive) CyberCyan else StarGray,
                                fontWeight = if (isActive) FontWeight.SemiBold
                                    else FontWeight.Normal)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // User list
            // User list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 0.dp,
                    bottom = 100.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            )
             {
                items(uiState.filteredUsers, key = { it.userId }) { user ->
                    FollowUserRow(
                        user         = user,
                        currentUserId= uiState.currentUserId,
                        isFollowing  = user.userId in uiState.followingIds,
                        isMutual     = user.userId in uiState.mutualIds,
                        isOwnProfile = uiState.isOwnProfile,
                        mode         = uiState.currentMode,
                        onTap        = { onUserTap(user.userId) },
                        onFollow     = { viewModel.follow(user.userId) },
                        onRemove     = { viewModel.removeFollower(user.userId) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FollowUserRow(
    user         : PublicGalaxy,
    currentUserId: String,
    isFollowing  : Boolean,
    isMutual     : Boolean,
    isOwnProfile : Boolean,
    mode         : FollowListMode,
    onTap        : () -> Unit,
    onFollow     : () -> Unit,
    onRemove     : () -> Unit
) {
    var showRemoveMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .drawBehind {
                drawRoundRect(Color(0x10FFFFFF),
                    cornerRadius = CornerRadius(14.dp.toPx()))
            }
            .combinedClickable(
                onClick    = onTap,
                onLongClick= { if (isOwnProfile && mode == FollowListMode.FOLLOWERS)
                    showRemoveMenu = true }
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Planet orb avatar
        Box(
            modifier = Modifier
                .size(52.dp)
                .drawBehind {
                    drawCircle(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF7B2FFF).copy(0.7f),
                                Color(0xFF050714)
                            ),
                            Offset(size.width*.35f, size.height*.3f),
                            size.minDimension*.75f
                        )
                    )
                    drawCircle(
                        if (isMutual) CyberCyan.copy(0.6f)
                        else Color(0x44FFFFFF),
                        style = Stroke(1.5.dp.toPx())
                    )
                }
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (user.avatarUrl != null) {
                AsyncImage(model = user.avatarUrl, contentDescription = null,
                    modifier = Modifier.fillMaxSize(.82f).clip(CircleShape),
                    contentScale = ContentScale.Crop)
            } else {
                Text(user.ownerName.take(1).uppercase(),
                    color = CyberCyan, fontWeight = FontWeight.Bold,
                    fontSize = 18.sp)
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    user.ownerName,
                    style = MaterialTheme.typography.titleLarge,
                    color = StarWhite, fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                if (isMutual) {
                    // Mutual badge
                    Box(
                        modifier = Modifier
                            .drawBehind {
                                drawRoundRect(CyberCyan.copy(0.12f),
                                    cornerRadius = CornerRadius(8.dp.toPx()))
                                drawRoundRect(CyberCyan.copy(0.35f),
                                    cornerRadius = CornerRadius(8.dp.toPx()),
                                    style = Stroke(0.5.dp.toPx()))
                            }
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("✦ Shared Galaxy", fontSize = 9.sp, color = CyberCyan)
                    }
                }
            }
            Text(
                user.galaxyName,
                fontSize = 12.sp, color = StarGray
            )
            Text(
                "${user.energyPoints}pt · ${user.vibe}",
                fontSize = 11.sp, color = StarGray.copy(0.6f)
            )
        }

        // Follow / Orbiting button
        if (user.userId != currentUserId) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .drawBehind {
                        if (isFollowing) {
                            drawRoundRect(Color(0x22FFFFFF),
                                cornerRadius = CornerRadius(20.dp.toPx()))
                            drawRoundRect(Color(0x44FFFFFF),
                                cornerRadius = CornerRadius(20.dp.toPx()),
                                style = Stroke(0.5.dp.toPx()))
                        } else {
                            drawRoundRect(CyberCyan.copy(0.12f),
                                cornerRadius = CornerRadius(20.dp.toPx()))
                            drawRoundRect(CyberCyan.copy(0.6f),
                                cornerRadius = CornerRadius(20.dp.toPx()),
                                style = Stroke(1.dp.toPx()))
                        }
                    }
                    .clickable(onClick = onFollow)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    if (isFollowing) "Orbiting" else "Enter Orbit",
                    fontSize = 12.sp,
                    color = if (isFollowing) StarGray else CyberCyan,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Dropdown for remove
        if (showRemoveMenu) {
            DropdownMenu(
                expanded = true,
                onDismissRequest = { showRemoveMenu = false },
                modifier = Modifier.background(Color(0xFF0D1035))
            ) {
                DropdownMenuItem(
                    text = {
                        Text("Remove from orbiting", color = Color(0xFFFF5252))
                    },
                    onClick = {
                        onRemove()
                        showRemoveMenu = false
                    }
                )
            }
        }
    }
}

enum class FollowListMode { FOLLOWERS, FOLLOWING }
