package com.kivi.kivigalaxyapp.ui.core.tabs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.data.model.UserProfile
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun SettingsTab(
    profile: UserProfile,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { SettingsSectionLabel("Profile") }
        item { SettingsRow("Display Name", profile.displayName, onClick = onEditProfile) }
        item { SettingsRow("Galaxy Name", profile.galaxyName, onClick = onEditProfile) }
        
        item { Spacer(Modifier.height(16.dp)) }
        
        item { SettingsSectionLabel("Account") }
        item { SettingsRow("Logout", "", isDestructive = true, onClick = onLogout) }
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = StarGray,
        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsRow(label: String, value: String, isDestructive: Boolean = false, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = Color(0x1AFFFFFF),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = if (isDestructive) Color(0xFFFF5252) else StarWhite)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value.isNotEmpty()) {
                    Text(value, color = StarGray, style = MaterialTheme.typography.labelSmall)
                }
                Icon(Icons.Default.ChevronRight, null, tint = StarGray, modifier = Modifier.size(16.dp))
            }
        }
    }
}
