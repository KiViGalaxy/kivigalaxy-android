package com.kivi.kivigalaxyapp.ui.profile.edit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun ProfileFieldRow(
    label          : String,
    value          : String,
    onChange       : (String) -> Unit,
    icon           : String,
    maxLength      : Int = 100,
    prefix         : String = "",
    keyboardType   : KeyboardType = KeyboardType.Text,
    trailingContent: (@Composable () -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(Color(0x08FFFFFF))
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(icon, fontSize = 18.sp, modifier = Modifier.width(24.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    label,
                    fontSize = 11.sp,
                    color    = StarGray,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(3.dp))
                BasicTextField(
                    value = value,
                    onValueChange = { if (it.length <= maxLength) onChange(it) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    textStyle = TextStyle(
                        color      = StarWhite,
                        fontSize   = 15.sp,
                        fontFamily = NunitoFamily
                    ),
                    cursorBrush = SolidColor(CyberCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                    decorationBox = { inner ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (prefix.isNotEmpty()) {
                                Text(prefix, color = StarGray, fontSize = 15.sp)
                            }
                            inner()
                        }
                    }
                )
            }

            trailingContent?.invoke()
        }

        // Focus underline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(
                    if (isFocused) CyberCyan.copy(0.6f)
                    else Color(0x15FFFFFF)
                )
        )
    }
}

@Composable
fun BioFieldRow(value: String, onChange: (String) -> Unit) {
    val maxBio = 150
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("✨", fontSize = 18.sp,
                modifier = Modifier.width(24.dp).padding(top = 2.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("Bio", fontSize = 11.sp, color = StarGray, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(3.dp))
                BasicTextField(
                    value = value,
                    onValueChange = { if (it.length <= maxBio) onChange(it) },
                    textStyle = TextStyle(
                        color = StarWhite, fontSize = 15.sp,
                        fontFamily = NunitoFamily, lineHeight = 22.sp
                    ),
                    cursorBrush = SolidColor(CyberCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                    decorationBox = { inner ->
                        if (value.isEmpty()) Text(
                            "Tell the universe who you are...",
                            color = StarGray.copy(0.5f), fontSize = 15.sp)
                        inner()
                    }
                )
            }

            Text(
                "${value.length}/$maxBio",
                fontSize = 10.sp,
                color = if (value.length > 130) Color(0xFFFFD740) else StarGray.copy(0.4f),
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(0.5.dp)
            .background(if (isFocused) CyberCyan.copy(0.6f) else Color(0x15FFFFFF)))
    }
}
