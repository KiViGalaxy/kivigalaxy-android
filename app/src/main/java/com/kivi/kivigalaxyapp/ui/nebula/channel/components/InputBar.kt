package com.kivi.kivigalaxyapp.ui.nebula.channel.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun InputBar(
    text          : String,
    onTextChange  : (String) -> Unit,
    onSend        : () -> Unit,
    onMediaTap    : () -> Unit,
    onVoiceHold   : () -> Unit,
    onVoiceRelease: (Long, List<Float>) -> Unit,
    onEmoji       : () -> Unit,
    onCamera      : () -> Unit,
    hasText       : Boolean,
    modifier      : Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderAlpha by animateFloatAsState(
        if (isFocused) 0.5f else 0.15f, label = "input_border"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xEE050714))
                    )
                )
            }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Camera
        IconButton(
            onClick = onCamera,
            modifier = Modifier.size(42.dp)
        ) {
            Text("📷", fontSize = 22.sp)
        }

        // Text field + emoji
        Box(
            modifier = Modifier
                .weight(1f)
                .drawBehind {
                    drawRoundRect(
                        Color(0xFF0D1035),
                        cornerRadius = CornerRadius(22.dp.toPx())
                    )
                    drawRoundRect(
                        CyberCyan.copy(borderAlpha),
                        cornerRadius = CornerRadius(22.dp.toPx()),
                        style = Stroke(1.dp.toPx())
                    )
                }
        ) {
            Row(
                modifier = Modifier.padding(
                    start = 16.dp, end = 6.dp,
                    top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BasicTextField(
                    value         = text,
                    onValueChange = onTextChange,
                    textStyle     = TextStyle(
                        color      = StarWhite,
                        fontSize   = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = NunitoFamily
                    ),
                    cursorBrush = SolidColor(CyberCyan),
                    maxLines    = 6,
                    modifier    = Modifier
                        .weight(1f)
                        .onFocusChanged { isFocused = it.isFocused },
                    decorationBox = { inner ->
                        if (text.isEmpty()) Text(
                            "Transmit a message...",
                            color    = StarGray.copy(0.5f),
                            fontSize = 14.sp
                        )
                        inner()
                    }
                )

                // Emoji + attach
                IconButton(onClick = onEmoji, modifier = Modifier.size(32.dp)) {
                    Text("✨", fontSize = 18.sp)
                }
                if (!hasText) {
                    IconButton(onClick = onMediaTap, modifier = Modifier.size(32.dp)) {
                        Text("🪐", fontSize = 18.sp)
                    }
                }
            }
        }

        // Voice OR Send
        AnimatedContent(
            targetState = hasText,
            transitionSpec = {
                (scaleIn(initialScale = 0.5f) + fadeIn()) togetherWith
                (scaleOut(targetScale = 0.5f) + fadeOut())
            },
            label = "send_voice"
        ) { showSend ->
            if (showSend) {
                // Send button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .drawBehind {
                            drawCircle(
                                Brush.radialGradient(
                                    listOf(CyberCyan, Color(0xFF0080AA))
                                )
                            )
                        }
                        .clickable(onClick = onSend),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📡", fontSize = 18.sp)
                }
            } else {
                // Voice hold button
                var holdStart by remember { mutableLongStateOf(0L) }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .drawBehind {
                            drawCircle(Color(0x33FFFFFF))
                            drawCircle(Color(0xFF00E5FF).copy(0.3f),
                                style = Stroke(1.dp.toPx()))
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    holdStart = System.currentTimeMillis()
                                    onVoiceHold()
                                    tryAwaitRelease()
                                    val duration = System.currentTimeMillis() - holdStart
                                    onVoiceRelease(duration, emptyList())
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎙", fontSize = 20.sp)
                }
            }
        }
    }
}
