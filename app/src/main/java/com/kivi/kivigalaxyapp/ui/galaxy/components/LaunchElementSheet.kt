package com.kivi.kivigalaxyapp.ui.galaxy.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.ElementType
import com.kivi.kivigalaxyapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchElementSheet(
    type: ElementType,
    isUploading: Boolean,
    onDismiss: () -> Unit,
    onLaunch: (String, String, Uri?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> selectedUri = uri }
    )

    BackHandler { if (!isUploading) onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpace.copy(alpha = 0.95f))
            .clickable(enabled = !isUploading) { onDismiss() }
    ) {
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.9f)
                .clickable(enabled = false) {},
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0E28)),
            shape = RoundedCornerShape(32.dp),
            border = BorderStroke(1.dp, type.color.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss, enabled = !isUploading) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = StarWhiteSoft)
                    }
                    Text(
                        text = "New ${type.label}",
                        style = KiviTypography.headlineSmall,
                        color = type.color
                    )
                    Box(modifier = Modifier.size(48.dp)) // Spacer
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Input Area based on type
                when (type) {
                    ElementType.THOUGHT, ElementType.IDEA -> {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { if (it.length <= 30) title = it },
                            label = { Text("Title (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors(type.color)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text(if (type == ElementType.THOUGHT) "What's on your mind?" else "Describe your idea...") },
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            colors = textFieldColors(type.color)
                        )
                    }
                    ElementType.MEMORY, ElementType.MEDIA -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(1.dp, type.color.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedUri != null) {
                                AsyncImage(
                                    model = selectedUri,
                                    contentDescription = "Selected Media",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(type.icon, contentDescription = null, tint = type.color, modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Tap to select Media", color = StarWhiteSoft)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("Caption...") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors(type.color)
                        )
                    }
                    ElementType.LINK -> {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Title") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors(type.color)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("https://...") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors(type.color)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { onLaunch(title, content, selectedUri) },
                    enabled = !isUploading && (content.isNotBlank() || selectedUri != null),
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = type.color),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Launch into Orbit", style = KiviTypography.titleLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun textFieldColors(accentColor: Color) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = StarWhite,
    unfocusedTextColor = StarWhiteSoft,
    focusedBorderColor = accentColor,
    unfocusedBorderColor = accentColor.copy(alpha = 0.3f),
    focusedLabelColor = accentColor,
    unfocusedLabelColor = StarWhiteSoft
)
