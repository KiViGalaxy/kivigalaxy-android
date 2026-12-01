package com.kivi.kivigalaxyapp.ui.profile.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.data.model.WhoCanMessage
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onBack   : () -> Unit,
    onLogout : () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
        HyperSpaceBackground(intensity = 0.25f)

        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind { drawRect(Color(0xEE050714)) }
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = StarWhite)
                }
                Text("Settings",
                    fontFamily = OrbitronFamily, fontWeight = FontWeight.Bold,
                    fontSize = 18.sp, color = StarWhite)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 60.dp)
            ) {
                // ── ACCOUNT ──────────────────────────────────────────
                item { SettingsGroupHeader("⚡ Account") }
                item {
                    SettingsNavRow("Change Email", Icons.Default.Email) {
                        viewModel.openChangeEmail()
                    }
                }
                item {
                    SettingsNavRow("Change Password", Icons.Default.Lock) {
                        viewModel.openChangePassword()
                    }
                }
                item {
                    SettingsNavRow("Phone Number", Icons.Default.Phone) {
                        viewModel.openPhone()
                    }
                }
                item {
                    SettingsNavRow("Connected Accounts", Icons.Default.Link) {
                        viewModel.openConnected()
                    }
                }

                // ── PRIVACY ──────────────────────────────────────────
                item { SettingsGroupHeader("🔐 Privacy") }
                item {
                    SettingsToggleRow(
                        label    = "Public Galaxy",
                        subtitle = "Anyone can visit and view your galaxy",
                        icon     = Icons.Default.Public,
                        checked  = uiState.isPublic,
                        onToggle = { viewModel.togglePublic(it) }
                    )
                }
                item {
                    SettingsOptionRow(
                        label    = "Who Can Message",
                        subtitle = uiState.whoCanMessage.displayName,
                        icon     = Icons.Default.Message,
                        onClick  = { viewModel.openWhoCanMessage() }
                    )
                }
                item {
                    SettingsToggleRow(
                        label    = "Show Online Status",
                        subtitle = "Let others see when you're active",
                        icon     = Icons.Default.Circle,
                        checked  = uiState.showOnlineStatus,
                        onToggle = { viewModel.toggleOnlineStatus(it) }
                    )
                }
                item {
                    SettingsToggleRow(
                        label    = "Read Receipts",
                        subtitle = "Show when you've seen transmissions",
                        icon     = Icons.Default.DoneAll,
                        checked  = uiState.showReadReceipts,
                        onToggle = { viewModel.toggleReadReceipts(it) }
                    )
                }
                item {
                    SettingsNavRow("Blocked Galaxies", Icons.Default.Block) {
                        viewModel.openBlocked()
                    }
                }

                // ── NOTIFICATIONS ─────────────────────────────────────
                item { SettingsGroupHeader("🔔 Signals & Notifications") }
                item {
                    SettingsToggleRow("Orbit Reactions", "When someone reacts to your planet",
                        Icons.Default.Star, uiState.notifyReactions) {
                        viewModel.toggleNotify(NotifyType.REACTIONS, it) }
                }
                item {
                    SettingsToggleRow("New Orbits", "When someone enters your orbit",
                        Icons.Default.PersonAdd, uiState.notifyFollows) {
                        viewModel.toggleNotify(NotifyType.FOLLOWS, it) }
                }
                item {
                    SettingsToggleRow("Transmissions", "New nebula messages",
                        Icons.Default.Chat, uiState.notifyMessages) {
                        viewModel.toggleNotify(NotifyType.MESSAGES, it) }
                }
                item {
                    SettingsToggleRow("Thought Threads", "Replies to your planets",
                        Icons.Default.Comment, uiState.notifyComments) {
                        viewModel.toggleNotify(NotifyType.COMMENTS, it) }
                }
                item {
                    SettingsToggleRow("Comet Boosts", "When someone reposts your planet",
                        Icons.Default.Repeat, uiState.notifyReposts) {
                        viewModel.toggleNotify(NotifyType.REPOSTS, it) }
                }

                // ── APPEARANCE ────────────────────────────────────────
                item { SettingsGroupHeader("🎨 Appearance") }
                item {
                    SettingsNavRow("Galaxy Theme", Icons.Default.Palette) {
                        viewModel.openTheme() }
                }
                item {
                    SettingsOptionRow("Animation Intensity",
                        when (uiState.animationIntensity) {
                            1f   -> "Full"
                            0.5f -> "Reduced"
                            else -> "Minimal"
                        }, Icons.Default.Animation) {
                        viewModel.cycleAnimationIntensity() }
                }
                item {
                    SettingsNavRow("Language", Icons.Default.Language) {
                        viewModel.openLanguage() }
                }

                // ── STORAGE ───────────────────────────────────────────
                item { SettingsGroupHeader("💾 Storage & Data") }
                item {
                    SettingsNavRow("Archive", Icons.Default.Archive) {
                        viewModel.openArchive() }
                }
                item {
                    SettingsActionRow("Clear Cache",
                        subtitle = "Free up ${uiState.cacheSize} of space",
                        icon = Icons.Default.CleaningServices,
                        isDestructive = false) {
                        viewModel.clearCache() }
                }

                // ── ABOUT ─────────────────────────────────────────────
                item { SettingsGroupHeader("ℹ️ About") }
                item {
                    SettingsNavRow("Help & Support", Icons.Default.Help) { }
                }
                item {
                    SettingsNavRow("Terms of Service", Icons.Default.Description) { }
                }
                item {
                    SettingsNavRow("Privacy Policy", Icons.Default.PrivacyTip) { }
                }
                item {
                    SettingsInfoRow("Version", "1.0.0 · Beta")
                }

                // ── DANGER ZONE ───────────────────────────────────────
                item { SettingsGroupHeader("⚠️ Account") }
                item {
                    SettingsActionRow("Logout", null, Icons.Default.Logout,
                        isDestructive = false) { onLogout() }
                }
                item {
                    SettingsActionRow("Delete Galaxy", null, Icons.Default.DeleteForever,
                        isDestructive = true) { viewModel.confirmDeleteAccount() }
                }
            }
        }

        // Dialogs Management
        uiState.activeDialog?.let { dialog ->
            when (dialog) {
                SettingsDialog.WHO_CAN_MESSAGE -> {
                    WhoCanMessageDialog(
                        current = uiState.whoCanMessage,
                        onSelect = { viewModel.updateWhoCanMessage(it) },
                        onDismiss = { viewModel.dismissDialog() }
                    )
                }
                SettingsDialog.CONFIRM_DELETE -> {
                    AlertDialog(
                        onDismissRequest = { viewModel.dismissDialog() },
                        title = { Text("Delete Galaxy?", color = StarWhite) },
                        text = { Text("This action is irreversible. All your planets, nebulas, and energy will be lost in the void.", color = StarGray) },
                        confirmButton = {
                            TextButton(onClick = { /* Implement delete */ }) {
                                Text("Delete", color = Color(0xFFFF5252))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { viewModel.dismissDialog() }) {
                                Text("Cancel", color = StarWhite)
                            }
                        },
                        containerColor = Color(0xFF0D1035)
                    )
                }
                else -> {
                    // Placeholder for other dialogs
                    AlertDialog(
                        onDismissRequest = { viewModel.dismissDialog() },
                        title = { Text(dialog.name.replace("_", " "), color = StarWhite) },
                        text = { Text("This feature is arriving in the next star-cycle.", color = StarGray) },
                        confirmButton = {
                            TextButton(onClick = { viewModel.dismissDialog() }) {
                                Text("Acknowledged", color = CyberCyan)
                            }
                        },
                        containerColor = Color(0xFF0D1035)
                    )
                }
            }
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.4f)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CyberCyan)
            }
        }
    }
}

@Composable
fun WhoCanMessageDialog(
    current: WhoCanMessage,
    onSelect: (WhoCanMessage) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Who Can Message", color = StarWhite) },
        text = {
            Column {
                WhoCanMessage.values().forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(option.displayName, color = StarWhite)
                        RadioButton(
                            selected = option == current,
                            onClick = { onSelect(option) },
                            colors = RadioButtonDefaults.colors(selectedColor = CyberCyan, unselectedColor = StarGray)
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = StarWhite)
            }
        },
        containerColor = Color(0xFF0D1035)
    )
}

// Reusable settings row components
@Composable
fun SettingsGroupHeader(title: String) {
    Text(
        title,
        style    = MaterialTheme.typography.labelSmall,
        color    = StarGray,
        letterSpacing = 1.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, top = 24.dp, bottom = 6.dp)
    )
}

@Composable
fun SettingsNavRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .drawBehind { drawRect(Color(0x06FFFFFF)) }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, null, tint = StarGray, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = StarWhite, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, null, tint = StarGray,
            modifier = Modifier.size(18.dp))
    }
    HorizontalDivider(color = Color(0x08FFFFFF), thickness = 0.5.dp,
        modifier = Modifier.padding(start = 54.dp))
}

@Composable
fun SettingsOptionRow(label: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, null, tint = StarGray, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = StarWhite)
            Text(subtitle, fontSize = 11.sp, color = CyberCyan)
        }
        Icon(Icons.Default.ChevronRight, null, tint = StarGray, modifier = Modifier.size(18.dp))
    }
    HorizontalDivider(color = Color(0x08FFFFFF), thickness = 0.5.dp,
        modifier = Modifier.padding(start = 54.dp))
}

@Composable
fun SettingsToggleRow(
    label    : String,
    subtitle : String,
    icon     : ImageVector,
    checked  : Boolean,
    onToggle : (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, null, tint = StarGray, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = StarWhite)
            Text(subtitle, fontSize = 11.sp, color = StarGray)
        }
        CosmicSwitch(checked = checked, onCheckedChange = onToggle)
    }
    HorizontalDivider(color = Color(0x08FFFFFF), thickness = 0.5.dp,
        modifier = Modifier.padding(start = 54.dp))
}

@Composable
fun SettingsActionRow(label: String, subtitle: String?, icon: ImageVector, isDestructive: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, null, tint = if (isDestructive) Color(0xFFFF5252) else StarGray, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = if (isDestructive) Color(0xFFFF5252) else StarWhite)
            if (subtitle != null) Text(subtitle, fontSize = 11.sp, color = StarGray)
        }
    }
    HorizontalDivider(color = Color(0x08FFFFFF), thickness = 0.5.dp,
        modifier = Modifier.padding(start = 54.dp))
}

@Composable
fun SettingsInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = StarGray)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = StarGray)
    }
}

@Composable
fun CosmicSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val thumbOffset by animateFloatAsState(
        if (checked) 1f else 0f,
        spring(Spring.DampingRatioMediumBouncy), label = "thumb"
    )
    val trackColor by animateColorAsState(
        if (checked) CyberCyan else Color(0x33FFFFFF), label = "track"
    )

    Box(
        modifier = Modifier
            .width(48.dp).height(26.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(trackColor)
            .clickable { onCheckedChange(!checked) }
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .offset(x = (2 + 22 * thumbOffset).dp, y = 3.dp)
                .clip(CircleShape)
                .background(Color.White)
                .drawBehind {
                    if (checked) {
                        drawCircle(CyberCyan.copy(0.3f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx())
                        )
                    }
                }
        )
    }
}
