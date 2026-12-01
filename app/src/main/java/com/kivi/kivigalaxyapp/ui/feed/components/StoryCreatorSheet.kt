package com.kivi.kivigalaxyapp.ui.feed.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryCreatorSheet(
    onDismiss: () -> Unit,
    onStoryCreated: (Uri, String) -> Unit
) {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var storyText by remember { mutableStateOf("") }
    var isTextMode by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Media Launchers
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) selectedUri = uri }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success -> if (success) { /* selectedUri is already set to temp file */ } }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> hasCameraPermission = isGranted }

    // Temp file for camera
    val tempUri = remember {
        val file = File(context.cacheDir, "camera_capture_${System.currentTimeMillis()}.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    }

    // High-fidelity entry animation
    val entryProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entryProgress.animateTo(1f, tween(500, easing = EaseOutExpo))
    }

    BackHandler { 
        if (isTextMode) isTextMode = false else onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .graphicsLayer {
                val scale = 0.9f + (0.1f * entryProgress.value)
                scaleX = scale
                scaleY = scale
                alpha = entryProgress.value
            }
    ) {
        // --- Background Content ---
        if (selectedUri != null) {
            AsyncImage(
                model = selectedUri,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(
                listOf(Color.Black.copy(0.3f), Color.Transparent, Color.Black.copy(0.4f))
            )))
        } else {
            // Futuristic Viewfinder / Placeholder
            Box(modifier = Modifier.fillMaxSize().background(DeepSpace), contentAlignment = Alignment.Center) {
                if (!hasCameraPermission) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CameraAlt, null, tint = CyberCyan, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(16.dp))
                        Text("CAMERA ACCESS REQUIRED", color = StarWhite, fontFamily = OrbitronFamily, fontSize = 12.sp)
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Text("ALLOW", color = DeepSpace, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Text("ALIGN WITH THE STARS", color = StarWhite.copy(0.3f), fontFamily = OrbitronFamily, letterSpacing = 8.sp)
                }
            }
        }

        // --- Top HUD Controls ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss, modifier = Modifier.background(Color.Black.copy(0.4f), CircleShape)) {
                Icon(Icons.Default.Close, null, tint = Color.White)
            }

            if (!isTextMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconButton(onClick = { isTextMode = true }, modifier = Modifier.background(Color.Black.copy(0.4f), CircleShape)) {
                        Icon(Icons.Default.TextFields, null, tint = Color.White)
                    }
                    IconButton(onClick = { /* Stickers */ }, modifier = Modifier.background(Color.Black.copy(0.4f), CircleShape)) {
                        Icon(Icons.Default.AddReaction, null, tint = Color.White)
                    }
                    IconButton(onClick = { /* Effects */ }, modifier = Modifier.background(Color.Black.copy(0.4f), CircleShape)) {
                        Icon(Icons.Default.AutoFixHigh, null, tint = Color.White)
                    }
                }
            } else {
                TextButton(onClick = { isTextMode = false }) {
                    Text("Done", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }

        // --- Text Editor Overlay ---
        AnimatedVisibility(
            visible = isTextMode,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.5f)).padding(32.dp), contentAlignment = Alignment.Center) {
                TextField(
                    value = storyText,
                    onValueChange = { storyText = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(
                        color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center, fontFamily = OrbitronFamily
                    ),
                    placeholder = {
                        Text("Type something...", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Color.White.copy(0.3f), fontSize = 36.sp, fontFamily = OrbitronFamily)
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, cursorColor = CyberCyan
                    )
                )
            }
        }

        // --- Bottom Action Bar ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 40.dp)
                .fillMaxWidth()
        ) {
            if (selectedUri == null) {
                // Instagram Capture Style
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                    // Gallery Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.White.copy(0.3f), RoundedCornerShape(8.dp))
                            .clickable { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PhotoLibrary, null, tint = Color.White)
                    }

                    // Main Shutter
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .border(5.dp, Color.White, CircleShape)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                if (hasCameraPermission) {
                                    selectedUri = tempUri
                                    cameraLauncher.launch(tempUri)
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                    )

                    // Flip Camera (Mock)
                    IconButton(onClick = { /* Flip */ }) {
                        Icon(Icons.Default.FlipCameraIos, null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
            } else {
                // Post Controls
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // "Your Story" Button (Instagram Style)
                    Surface(
                        onClick = { onStoryCreated(selectedUri!!, storyText) },
                        color = Color.White.copy(0.15f),
                        shape = RoundedCornerShape(30.dp),
                        modifier = Modifier.height(50.dp).weight(1f).padding(end = 12.dp)
                    ) {
                        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(CyberCyan), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, null, tint = DeepSpace, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text("Your Pulse", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    // Circular Share Button
                    Surface(
                        onClick = { onStoryCreated(selectedUri!!, storyText) },
                        color = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.ChevronRight, null, tint = Color.Black)
                        }
                    }
                }
            }
        }
    }
}
