package com.kivi.kivigalaxyapp.ui.profile.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarGray

@Composable
fun StatConstellation(
    energyPoints: Int,
    followerCount: Int,
    postCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        listOf(
            Triple("⚡", "$energyPoints", "Energy"),
            Triple("👥", "$followerCount", "Followers"),
            Triple("🪐", "$postCount", "Planets")
        ).forEach { (icon, value, label) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(icon, fontSize = 16.sp)
                Text(value, style = MaterialTheme.typography.titleLarge,
                    color = CyberCyan, fontFamily = OrbitronFamily, fontSize = 18.sp)
                Text(label, style = MaterialTheme.typography.labelSmall, color = StarGray)
            }
        }
    }
}
