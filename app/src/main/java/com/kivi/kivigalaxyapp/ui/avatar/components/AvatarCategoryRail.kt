package com.kivi.kivigalaxyapp.ui.avatar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.avatar.AvatarCategory
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun AvatarCategoryRail(
    selectedCategory: AvatarCategory,
    onSelect: (AvatarCategory) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(AvatarCategory.values()) { category ->
            val isSelected = selectedCategory == category
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onSelect(category) }
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = category.icon,
                    fontSize = 22.sp,
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .alpha(if (isSelected) 1f else 0.5f)
                )
                Text(
                    text = category.label,
                    fontSize = 11.sp,
                    color = if (isSelected) StarWhite else StarGray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(width = 16.dp, height = 2.dp)
                            .background(CyberCyan)
                    )
                }
            }
        }
    }
}
