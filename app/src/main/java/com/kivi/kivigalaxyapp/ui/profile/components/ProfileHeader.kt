package com.kivi.kivigalaxyapp.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.UserProfile
import com.kivi.kivigalaxyapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileHeader(
    profile: UserProfile,
    isCurrentUser: Boolean = false,
    onEditProfile: () -> Unit = {},
    onCustomizeAvatar: () -> Unit = {},
    onFollow: () -> Unit = {},
    onMessage: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.3f))
    ) {
        // 1. Banner Image with Gradient Overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            AsyncImage(
                model = profile.bannerUrl ?: "https://images.unsplash.com/photo-1464802686167-b939a6910659?q=80&w=1000",
                contentDescription = "Banner",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                        )
                    )
            )
        }

        // 2. Avatar and Action Buttons (Overlapping)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .offset(y = (-45).dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(3.dp, PurpleGlow, CircleShape)
            ) {
                AsyncImage(
                    model = profile.photoUrl,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Buttons
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isCurrentUser) {
                    OutlinedButton(
                        onClick = onEditProfile,
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Brush.linearGradient(listOf(CyberCyan, PurpleGlow))),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StarWhite),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onCustomizeAvatar,
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Brush.linearGradient(listOf(NebulaPurple, PurpleGlow))),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StarWhite),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Avatar", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onFollow,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StarWhite, contentColor = Color.Black),
                        modifier = Modifier.height(36.dp).weight(1f, fill = false)
                    ) {
                        Text("Follow", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = onMessage,
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Brush.linearGradient(listOf(CyberCyan, NebulaPurple))),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StarWhite),
                        modifier = Modifier.height(36.dp).weight(1f, fill = false)
                    ) {
                        Text("Message", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // 3. Name, Handle, Bio
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .offset(y = (-30).dp)
        ) {
            Text(
                text = profile.displayName,
                style = KiviTypography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = OrbitronFamily,
                    letterSpacing = 1.sp
                ),
                color = StarWhite
            )
            Text(
                text = "@${profile.handle.ifEmpty { profile.displayName.lowercase().replace(" ", "_") }}",
                style = KiviTypography.bodyMedium,
                color = StarGray
            )

            if (profile.bio.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = profile.bio,
                    style = KiviTypography.bodyLarge,
                    color = StarWhite,
                    lineHeight = 20.sp
                )
            }

            // 4. Meta Info (Location, Date)
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (profile.location.isNotEmpty()) {
                    MetaItem(icon = Icons.Default.LocationOn, text = profile.location)
                }
                MetaItem(
                    icon = Icons.Default.CalendarMonth,
                    text = "Joined ${formatDate(profile.joinedAt)}"
                )
            }

            // 5. Following/Followers
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                CountItem(count = profile.followingCount, label = "Following")
                CountItem(count = profile.followerCount, label = "Followers")
            }

            // 6. Interests (Tinder-style)
            if (profile.interests.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Interests",
                    style = KiviTypography.titleSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    mainAxisSpacing = 8.dp,
                    crossAxisSpacing = 8.dp
                ) {
                    profile.interests.forEach { interest ->
                        InterestChip(interest)
                    }
                }
            }
        }
    }
}

@Composable
fun MetaItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, modifier = Modifier.size(16.dp), tint = StarGray)
        Spacer(Modifier.width(4.dp))
        Text(text, style = KiviTypography.bodySmall, color = StarGray)
    }
}

@Composable
fun CountItem(count: Int, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = formatCount(count),
            style = KiviTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = StarWhite
        )
        Spacer(Modifier.width(4.dp))
        Text(text = label, style = KiviTypography.bodyMedium, color = StarGray)
    }
}

@Composable
fun InterestChip(text: String) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = KiviTypography.labelSmall,
            color = CyberCyan
        )
    }
}

fun formatDate(timestamp: Long): String {
    if (timestamp == 0L) return "Recent"
    val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun formatCount(count: Int): String {
    return when {
        count >= 1_000_000 -> "%.1fM".format(count / 1_000_000.0)
        count >= 1_000 -> "%.1fK".format(count / 1_000.0)
        else -> count.toString()
    }
}

@Composable
fun FlowRow(
    mainAxisSpacing: androidx.compose.ui.unit.Dp,
    crossAxisSpacing: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(content) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        val rows = mutableListOf<List<androidx.compose.ui.layout.Placeable>>()
        var currentRow = mutableListOf<androidx.compose.ui.layout.Placeable>()
        var currentRowWidth = 0

        placeables.forEach { placeable ->
            if (currentRowWidth + placeable.width + mainAxisSpacing.roundToPx() > constraints.maxWidth && currentRow.isNotEmpty()) {
                rows.add(currentRow)
                currentRow = mutableListOf()
                currentRowWidth = 0
            }
            currentRow.add(placeable)
            currentRowWidth += placeable.width + mainAxisSpacing.roundToPx()
        }
        rows.add(currentRow)

        val height = rows.sumOf { row -> row.maxOf { it.height } + crossAxisSpacing.roundToPx() }
        layout(constraints.maxWidth, height) {
            var y = 0
            rows.forEach { row ->
                var x = 0
                val rowHeight = row.maxOf { it.height }
                row.forEach { placeable ->
                    placeable.placeRelative(x, y)
                    x += placeable.width + mainAxisSpacing.roundToPx()
                }
                y += rowHeight + crossAxisSpacing.roundToPx()
            }
        }
    }
}
