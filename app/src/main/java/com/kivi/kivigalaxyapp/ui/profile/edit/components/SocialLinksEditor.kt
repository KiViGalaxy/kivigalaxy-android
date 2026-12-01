package com.kivi.kivigalaxyapp.ui.profile.edit.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun SocialLinksEditor(
    links    : Map<String, String>,
    onChange : (String, String) -> Unit
) {
    val platforms = listOf(
        "Instagram" to "📸",
        "Twitter"   to "🐦",
        "LinkedIn"  to "💼",
        "GitHub"    to "💻",
        "Discord"   to "🎮"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        platforms.forEach { (name, icon) ->
            ProfileFieldRow(
                label = name,
                value = links[name] ?: "",
                onChange = { onChange(name, it) },
                icon = icon,
                keyboardType = KeyboardType.Uri,
                prefix = "link/ "
            )
        }
    }
}
