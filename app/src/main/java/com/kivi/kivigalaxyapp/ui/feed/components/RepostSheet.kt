package com.kivi.kivigalaxyapp.ui.feed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.data.model.CosmicPost
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun RepostSheet(
    post     : CosmicPost,
    onRepost : () -> Unit,         // plain repost
    onQuote  : (String) -> Unit,   // quote repost with text
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf<RepostMode?>(null) }
    var quoteText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color(0xF5050714))
                .clickable(enabled = false) {}
        ) {
            // Handle
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .padding(top = 12.dp)
                    .background(Color(0x55FFFFFF), RoundedCornerShape(2.dp))
                    .align(Alignment.CenterHorizontally)
            )

            when (mode) {
                null -> {
                    Text("How do you want to spread this?",
                        style = KiviTypography.titleLarge,
                        color = StarWhite, modifier = Modifier.padding(20.dp))

                    Spacer(Modifier.height(8.dp))

                    // Option 1: Instant repost
                    RepostOptionRow(
                        icon = "⟲", title = "Comet Boost",
                        subtitle = "Instantly boost this post to your galaxy",
                        onClick = { onRepost(); onDismiss() }
                    )

                    // Option 2: Quote repost
                    RepostOptionRow(
                        icon = "✍️", title = "Quote Launch",
                        subtitle = "Add your own transmission to this post",
                        onClick = { mode = RepostMode.QUOTE }
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                }
                RepostMode.QUOTE -> {
                    Column(Modifier.padding(20.dp)) {
                        Text("Quote Launch",
                            style = KiviTypography.titleLarge,
                            color = StarWhite, fontFamily = OrbitronFamily)
                        Spacer(Modifier.height(16.dp))

                        // Quote text input
                        BasicTextField(
                            value = quoteText,
                            onValueChange = { quoteText = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .drawBehind {
                                    drawRoundRect(Color(0x22FFFFFF),
                                        cornerRadius = CornerRadius(14.dp.toPx()))
                                }
                                .padding(12.dp),
                            textStyle = TextStyle(color = StarWhite, fontSize = 15.sp),
                            cursorBrush = SolidColor(CyberCyan),
                            decorationBox = { inner ->
                                if (quoteText.isEmpty()) Text(
                                    "Add your transmission...", color = StarGray)
                                inner()
                            }
                        )

                        Spacer(Modifier.height(12.dp))

                        // Original post preview box
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                drawRoundRect(Color(0x22FFFFFF),
                                    cornerRadius = CornerRadius(12.dp.toPx()))
                                drawRoundRect(NebulaPurple.copy(0.4f),
                                    cornerRadius = CornerRadius(12.dp.toPx()),
                                    style = Stroke(0.5.dp.toPx()))
                            }
                            .padding(12.dp)) {
                            Column {
                                Text("${post.authorName} · ${post.authorGalaxyName}",
                                    fontSize = 11.sp, color = StarGray)
                                Spacer(Modifier.height(4.dp))
                                Text(post.text, fontSize = 13.sp,
                                    color = StarWhiteSoft, maxLines = 3,
                                    overflow = TextOverflow.Ellipsis)
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (quoteText.isNotEmpty()) {
                                    onQuote(quoteText); onDismiss()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            shape = RoundedCornerShape(28.dp)
                        ) {
                            Text("Launch into Orbit", color = DeepSpace, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

enum class RepostMode { QUOTE }

@Composable
fun RepostOptionRow(icon: String, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(icon, fontSize = 28.sp)
        Column {
            Text(title, style = KiviTypography.titleLarge,
                color = StarWhite)
            Text(subtitle, style = KiviTypography.labelSmall,
                color = StarGray)
        }
    }
    HorizontalDivider(color = Color(0x22FFFFFF), thickness = 0.5.dp)
}
