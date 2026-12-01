package com.kivi.kivigalaxyapp.ui.nebula.group

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.R
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun CreateGroupScreen(
    viewModel: CreateGroupViewModel = hiltViewModel(),
    onGroupCreated: (String) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        // Background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF050714), Color(0xFF0A0E2A))
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = StarWhite)
                }
                Text(
                    "New Galaxy Cluster",
                    style = MaterialTheme.typography.titleLarge,
                    color = StarWhite,
                    fontFamily = OrbitronFamily,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { viewModel.createGroup(onGroupCreated) },
                    enabled = uiState.groupName.isNotBlank() && uiState.selectedUserIds.isNotEmpty() && !uiState.isLoading
                ) {
                    Text(
                        "Form",
                        color = if (uiState.groupName.isNotBlank() && uiState.selectedUserIds.isNotEmpty()) CyberCyan else StarGray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Group Name Input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Group Avatar Placeholder
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A1A3A))
                        .border(1.dp, CyberCyan.copy(0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👥", fontSize = 28.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    BasicTextField(
                        value = uiState.groupName,
                        onValueChange = { viewModel.onGroupNameChange(it) },
                        textStyle = TextStyle(
                            color = StarWhite,
                            fontSize = 18.sp,
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        cursorBrush = SolidColor(CyberCyan),
                        decorationBox = { inner ->
                            if (uiState.groupName.isEmpty()) {
                                Text("Cluster Name...", color = StarGray.copy(0.5f), fontSize = 18.sp)
                            }
                            inner()
                        }
                    )
                    Divider(color = CyberCyan.copy(0.3f), thickness = 1.dp, modifier = Modifier.padding(top = 4.dp))
                }
            }

            // Selected Users Horizontal Rail
            if (uiState.selectedUserIds.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(uiState.availableUsers.filter { it.userId in uiState.selectedUserIds }) { user ->
                        SelectedUserChip(user = user, onRemove = { viewModel.toggleUserSelection(user.userId) })
                    }
                }
            }

            // Search Users
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0D1035))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint = StarGray, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        textStyle = TextStyle(color = StarWhite, fontSize = 14.sp),
                        cursorBrush = SolidColor(CyberCyan),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (uiState.searchQuery.isEmpty()) {
                                Text("Search signals...", color = StarGray.copy(0.5f), fontSize = 14.sp)
                            }
                            inner()
                        }
                    )
                }
            }

            // User List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                val filteredUsers = uiState.availableUsers.filter {
                    it.ownerName.contains(uiState.searchQuery, ignoreCase = true)
                }
                items(filteredUsers) { user ->
                    UserSelectionRow(
                        user = user,
                        isSelected = uiState.selectedUserIds.contains(user.userId),
                        onToggle = { viewModel.toggleUserSelection(user.userId) }
                    )
                }
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = CyberCyan)
        }
    }
}

@Composable
fun SelectedUserChip(user: PublicGalaxy, onRemove: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.width(60.dp)
    ) {
        Box(modifier = Modifier.size(50.dp)) {
            AsyncImage(
                model = user.avatarUrl ?: R.mipmap.ic_kivigalaxy_foreground,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.TopEnd)
                    .background(Color(0xFF1A1A3A), CircleShape)
                    .border(1.dp, Color.White.copy(0.2f), CircleShape)
                    .clickable { onRemove() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Close, null, tint = StarWhite, modifier = Modifier.size(12.dp))
            }
        }
        Text(
            user.ownerName.split(" ").first(),
            fontSize = 11.sp,
            color = StarWhiteSoft,
            maxLines = 1
        )
    }
}

@Composable
fun UserSelectionRow(
    user: PublicGalaxy,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImage(
            model = user.avatarUrl ?: R.mipmap.ic_kivigalaxy_foreground,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFF1A1A3A)),
            contentScale = ContentScale.Crop
        )
        
        Column(modifier = Modifier.weight(1f)) {
            Text(user.ownerName, color = StarWhite, fontWeight = FontWeight.SemiBold)
            Text("@${user.userId.take(8)}", color = StarGray, fontSize = 12.sp)
        }

        Box(
            modifier = Modifier
                .size(24.dp)
                .drawBehind {
                    if (isSelected) {
                        drawCircle(CyberCyan)
                    } else {
                        drawCircle(Color.Transparent)
                        drawCircle(Color.White.copy(0.2f), style = Stroke(2.dp.toPx()))
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(16.dp))
            }
        }
    }
}
