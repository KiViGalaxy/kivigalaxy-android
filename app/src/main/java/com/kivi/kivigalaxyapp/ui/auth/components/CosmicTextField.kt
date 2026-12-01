package com.kivi.kivigalaxyapp.ui.auth.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.NunitoFamily

@Composable
fun CosmicTextField(
    value        : String,
    onValueChange: (String) -> Unit,
    label        : String,
    icon         : String,
    isPassword   : Boolean = false,
    showPassword : Boolean = false,
    onTogglePass : (() -> Unit)? = null,
    keyboardType : KeyboardType = KeyboardType.Text,
    errorMessage : String? = null,
    modifier     : Modifier = Modifier
) {
    val isFocused    = remember { mutableStateOf(false) }
    val borderColor  by animateColorAsState(
        if (isFocused.value) Color(0xFF00E5FF) else Color(0x44FFFFFF),
        label = "border"
    )
    val glowAlpha by animateFloatAsState(
        if (isFocused.value) .12f else 0f,
        label = "glow"
    )

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Outer glow when focused
                    drawRoundRect(Color(0xFF00E5FF).copy(glowAlpha),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(6.dp.toPx()))
                    // Background
                    drawRoundRect(Color(0xFF0D1035),
                        cornerRadius = CornerRadius(16.dp.toPx()))
                    // Border
                    drawRoundRect(borderColor,
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(1.dp.toPx()))
                }
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(icon, fontSize = 18.sp, modifier = Modifier.padding(vertical = 14.dp))

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    visualTransformation = if (isPassword && !showPassword)
                        PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType,
                        imeAction = ImeAction.Next
                    ),
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 15.sp,
                        fontFamily = NunitoFamily
                    ),
                    cursorBrush = SolidColor(Color(0xFF00E5FF)),
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 14.dp)
                        .onFocusChanged { isFocused.value = it.isFocused },
                    decorationBox = { inner ->
                        if (value.isEmpty()) Text(label,
                            color = Color.White.copy(.35f), fontSize = 15.sp)
                        inner()
                    }
                )

                if (isPassword && onTogglePass != null) {
                    Text(if (showPassword) "🙈" else "👁",
                        fontSize = 16.sp,
                        modifier = Modifier.clickable { onTogglePass() })
                }
            }
        }

        if (errorMessage != null) {
            Text(errorMessage,
                fontSize = 11.sp,
                color = Color(0xFFFF5252),
                modifier = Modifier.padding(start = 8.dp, top = 4.dp))
        }
    }
}
