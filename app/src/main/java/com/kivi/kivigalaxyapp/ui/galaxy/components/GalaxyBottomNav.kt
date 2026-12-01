package com.kivi.kivigalaxyapp.ui.galaxy.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.signals.components.SignalBadge
import com.kivi.kivigalaxyapp.ui.theme.*

sealed class GalaxyNavItem(
    val route: String,
    val icon: Any, // Can be ImageVector or String (emoji)
    val label: String
) {
    object Add : GalaxyNavItem("add", Icons.Default.Add, "Add")
    object Nearby : GalaxyNavItem("nearby", Icons.Default.Explore, "Nearby")
    object Home : GalaxyNavItem("home", Icons.Default.Circle, "")
    object Signals : GalaxyNavItem("signals", Icons.Default.Notifications, "Signals")
    object Nebula : GalaxyNavItem("nebula", "📡", "Nebula")
}

@Composable
fun GalaxyBottomNav(
    currentRoute: String,
    unreadSignals: Int = 0,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        GalaxyNavItem.Add,
        GalaxyNavItem.Nearby,
        GalaxyNavItem.Home,
        GalaxyNavItem.Signals,
        GalaxyNavItem.Nebula
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .drawBehind {
                    drawRoundRect(
                        color = Color(0x99050714),
                        cornerRadius = CornerRadius(36.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0x33FFFFFF),
                        cornerRadius = CornerRadius(36.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                Box(contentAlignment = Alignment.Center) {
                    if (item is GalaxyNavItem.Home) {
                        HomeNavOrb(
                            onClick = { onNavigate(item.route) },
                            isActive = currentRoute == item.route
                        )
                    } else {
                        NavItem(
                            item = item,
                            isSelected = currentRoute == item.route,
                            onClick = { onNavigate(item.route) }
                        )
                    }

                    if (item is GalaxyNavItem.Signals && unreadSignals > 0) {
                        SignalBadge(
                            count = unreadSignals,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeNavOrb(isActive: Boolean, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "home_orb")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f, targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ), label = "home_glow"
    )

    Box(
        modifier = Modifier
            .size(56.dp)
            .offset(y = (-20).dp)
            .drawBehind {
                drawCircle(color = CyberCyan.copy(alpha = glowAlpha * 0.25f),
                    radius = size.minDimension * 0.7f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isActive) listOf(CyberCyan, NebulaPurple) else listOf(StarWhite.copy(0.2f), Color.Gray.copy(0.2f)),
                        radius = size.minDimension / 2f
                    )
                )
                if (isActive) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.4f),
                        radius = size.minDimension / 2.5f,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Public,
            contentDescription = "Home",
            tint = if (isActive) Color.White else Color.White.copy(0.7f),
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun NavItem(
    item: GalaxyNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val iconAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.5f,
        label = "nav_alpha"
    )

    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (item.icon is ImageVector) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = if (isSelected) CyberCyan else StarWhite.copy(alpha = iconAlpha),
                modifier = Modifier.size(24.dp)
            )
        } else if (item.icon is String) {
            Text(
                text = item.icon,
                fontSize = 20.sp,
                modifier = Modifier.size(24.dp)
            )
        }
        
        if (item.label.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.label,
                style = KiviTypography.labelSmall,
                color = if (isSelected) CyberCyan else StarGray,
                fontSize = 10.sp
            )
        }
    }
}
