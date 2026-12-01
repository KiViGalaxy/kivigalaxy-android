package com.kivi.kivigalaxyapp.ui.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.search.components.SearchBar
import com.kivi.kivigalaxyapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InviteCollaboratorSheet(
    onSearch: (String) -> Unit,
    searchResults: List<PublicGalaxy>,
    onInvite: (PublicGalaxy) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF050714),
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Build a Shared Galaxy",
                style = MaterialTheme.typography.headlineMedium,
                color = StarWhite,
                fontFamily = OrbitronFamily
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Invite another explorer to co-create with you",
                style = MaterialTheme.typography.bodyMedium,
                color = StarGray
            )
            Spacer(Modifier.height(20.dp))

            SearchBar(
                query = "", // Internal state would handle this in a real app
                hint = "Search by galaxy name...",
                onQueryChange = onSearch
            )

            Spacer(Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(searchResults, key = { it.userId }) { galaxy ->
                    CollaboratorSearchRow(
                        galaxy = galaxy,
                        onInvite = { onInvite(galaxy) }
                    )
                }
            }
            
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun CollaboratorSearchRow(
    galaxy: PublicGalaxy,
    onInvite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .drawBehind {
                drawRoundRect(Color(0x22FFFFFF), cornerRadius = CornerRadius(14.dp.toPx()))
                drawRoundRect(
                    Color(0x33FFFFFF),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(0.5.dp.toPx())
                )
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF1A1A3E))
        ) {
            if (galaxy.avatarUrl != null) {
                AsyncImage(
                    model = galaxy.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = galaxy.ownerName,
                style = MaterialTheme.typography.bodyMedium,
                color = StarWhite,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = galaxy.galaxyName,
                style = MaterialTheme.typography.labelSmall,
                color = StarGray
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .drawBehind {
                    drawRoundRect(NebulaPurple.copy(0.4f), cornerRadius = CornerRadius(20.dp.toPx()))
                    drawRoundRect(
                        PurpleGlow.copy(0.5f),
                        cornerRadius = CornerRadius(20.dp.toPx()),
                        style = Stroke(1.dp.toPx())
                    )
                }
                .clickable(onClick = onInvite)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text("Invite", style = MaterialTheme.typography.labelSmall, color = PurpleGlow)
        }
    }
}
