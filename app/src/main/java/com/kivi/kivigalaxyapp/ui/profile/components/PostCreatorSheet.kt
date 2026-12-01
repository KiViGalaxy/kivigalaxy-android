package com.kivi.kivigalaxyapp.ui.profile.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.data.model.GalaxyPost
import com.kivi.kivigalaxyapp.data.model.PostType
import com.kivi.kivigalaxyapp.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCreatorSheet(
    onDismiss: () -> Unit,
    onPostCreated: (GalaxyPost) -> Unit
) {
    var selectedType by remember { mutableStateOf<PostType?>(null) }
    var content by remember { mutableStateOf("") }
    var selectedMediaUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var editingMediaUri by remember { mutableStateOf<Uri?>(null) }
    
    val sheetOffset = remember { Animatable(1000f) }
    val scrimAlpha = animateFloatAsState(if (sheetOffset.value < 1000f) 0.8f else 0f, label = "scrim")

    LaunchedEffect(Unit) {
        sheetOffset.animateTo(
            targetValue = 0f,
            animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha.value))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() }
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .graphicsLayer { translationY = sheetOffset.value }
                .clickable(enabled = false) {},
            color = Color(0xFF02040D),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            border = BorderStroke(1.dp, Brush.verticalGradient(listOf(Color.White.copy(0.15f), Color.Transparent)))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Multi-step Navigation
                AnimatedContent(
                    targetState = selectedType,
                    transitionSpec = {
                        if (targetState != null) {
                            slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                        } else {
                            slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                        }
                    },
                    label = "CreatorSteps"
                ) { type ->
                    if (type == null) {
                        CreatorTypeSelection(onTypeSelected = { selectedType = it })
                    } else {
                        PremiumPostComposer(
                            type = type,
                            content = content,
                            selectedMediaUris = selectedMediaUris,
                            onContentChange = { content = it },
                            onMediaSelected = { selectedMediaUris = it },
                            onEditMedia = { editingMediaUri = it },
                            onBack = { selectedType = null },
                            onPost = {
                                onPostCreated(
                                    GalaxyPost(
                                        id = UUID.randomUUID().toString(),
                                        userId = "me",
                                        type = type,
                                        content = content,
                                        mediaUrls = selectedMediaUris.map { it.toString() },
                                        timestamp = System.currentTimeMillis()
                                    )
                                )
                                onDismiss()
                            }
                        )
                    }
                }

                // High-Fidelity Editor Overlay
                if (editingMediaUri != null) {
                    MediaEditorOverlay(
                        uri = editingMediaUri!!,
                        onDismiss = { editingMediaUri = null },
                        onSave = { /* Logic for saving edited image would go here */ 
                            editingMediaUri = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CreatorTypeSelection(onTypeSelected: (PostType) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(12.dp))
        Box(Modifier.width(40.dp).height(4.dp).background(Color(0x33FFFFFF), RoundedCornerShape(2.dp)).align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(32.dp))
        
        Text(
            "CHOOSE YOUR\nTRANSMISSION", 
            style = MaterialTheme.typography.headlineMedium, 
            color = StarWhite, 
            fontFamily = OrbitronFamily, 
            textAlign = TextAlign.Center, 
            modifier = Modifier.fillMaxWidth(),
            lineHeight = 34.sp
        )
        Text(
            "How would you like to manifest in the galaxy today?",
            color = StarGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        
        Spacer(Modifier.height(40.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.height(550.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            userScrollEnabled = false
        ) {
            items(PostType.entries) { type ->
                PostTypeCard(type = type, onClick = { onTypeSelected(type) })
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
fun PostTypeCard(type: PostType, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "scale")

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F111A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        interactionSource = interactionSource
    ) {
        Column(
            modifier = Modifier.fillMaxSize(), 
            verticalArrangement = Arrangement.Center, 
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(50.dp).background(Brush.radialGradient(listOf(CyberCyan.copy(0.15f), Color.Transparent)), CircleShape))
                Text(type.icon, fontSize = 34.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(type.label, color = StarWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = OrbitronFamily)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumPostComposer(
    type: PostType,
    content: String,
    selectedMediaUris: List<Uri>,
    onContentChange: (String) -> Unit,
    onMediaSelected: (List<Uri>) -> Unit,
    onEditMedia: (Uri) -> Unit,
    onBack: () -> Unit,
    onPost: () -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        if (uris.isNotEmpty()) onMediaSelected(selectedMediaUris + uris)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), 
            horizontalArrangement = Arrangement.SpaceBetween, 
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = StarWhite) }
            Text(
                "NEW ${type.label.uppercase()}", 
                color = StarWhite, 
                fontFamily = OrbitronFamily, 
                letterSpacing = 2.sp, 
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onPost,
                enabled = content.isNotBlank() || selectedMediaUris.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    disabledContainerColor = Color.DarkGray
                ),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("LAUNCH", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
        }

        // Main Composer Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.DarkGray)
                ) {
                    // Current User Avatar placeholder
                }
                Spacer(Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    TextField(
                        value = content,
                        onValueChange = onContentChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { 
                            Text(
                                "What's echoing in your sector?", 
                                color = StarGray, 
                                fontSize = 18.sp,
                                fontFamily = OrbitronFamily,
                                fontWeight = FontWeight.Light
                            ) 
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = StarWhite,
                            unfocusedTextColor = StarWhite,
                            cursorColor = CyberCyan
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 18.sp, lineHeight = 26.sp)
                    )
                    
                    if (selectedMediaUris.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(selectedMediaUris) { uri ->
                                MediaPreviewCard(
                                    uri = uri, 
                                    onRemove = { onMediaSelected(selectedMediaUris - uri) },
                                    onEdit = { onEditMedia(uri) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Tool Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF0A0C16),
            border = BorderStroke(1.dp, Color.White.copy(0.05f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { 
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) 
                }) { 
                    Icon(Icons.Default.PhotoLibrary, "Media", tint = CyberCyan, modifier = Modifier.size(26.dp)) 
                }
                IconButton(onClick = {}) { Icon(Icons.Default.CameraAlt, "Camera", tint = CyberCyan, modifier = Modifier.size(24.dp)) }
                IconButton(onClick = {}) { Icon(Icons.Default.SentimentSatisfiedAlt, "Emoji", tint = CyberCyan, modifier = Modifier.size(24.dp)) }
                IconButton(onClick = {}) { Icon(Icons.Default.LocationOn, "Location", tint = CyberCyan, modifier = Modifier.size(24.dp)) }
                
                Spacer(Modifier.weight(1f))
                
                val limit = 280
                val progress = (content.length.toFloat() / limit).coerceIn(0f, 1f)
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(end = 8.dp)) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.dp,
                        color = when {
                            content.length > limit -> Color.Red
                            content.length > limit - 20 -> Color.Yellow
                            else -> CyberCyan
                        },
                        trackColor = Color.White.copy(0.1f)
                    )
                    if (content.length > limit - 20) {
                        Text(
                            (limit - content.length).toString(), 
                            color = StarGray, 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MediaPreviewCard(uri: Uri, onRemove: () -> Unit, onEdit: () -> Unit) {
    Box(
        modifier = Modifier
            .size(200.dp, 280.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.DarkGray)
    ) {
        AsyncImage(
            model = uri, 
            contentDescription = null, 
            modifier = Modifier.fillMaxSize(), 
            contentScale = ContentScale.Crop
        )
        
        // Overlay Controls
        Box(
            modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(0.3f), Color.Transparent, Color.Black.copy(0.5f))))
        )
        
        IconButton(
            onClick = onRemove, 
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(32.dp)
                .background(Color.Black.copy(0.6f), CircleShape)
        ) {
            Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        
        Button(
            onClick = onEdit,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .height(32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(0.9f)),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
        ) {
            Icon(Icons.Default.Edit, null, tint = Color.Black, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("EDIT", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MediaEditorOverlay(
    uri: Uri,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Editor Toolbar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp).statusBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { 
                        Text("Cancel", color = Color.White, fontSize = 16.sp) 
                    }
                    Text(
                        "EDIT MEDIA", 
                        color = StarWhite, 
                        fontFamily = OrbitronFamily, 
                        fontSize = 14.sp,
                        letterSpacing = 2.sp
                    )
                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Done", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
                
                // Image Canvas
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = uri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().aspectRatio(3f/4f),
                        contentScale = ContentScale.Fit
                    )
                }
                
                // Adjustment Tools (Mock Premium UI)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF0A0C16).copy(alpha = 0.9f),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).navigationBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            EditorToolItem(Icons.Default.Crop, "Crop")
                            EditorToolItem(Icons.Default.FilterVintage, "Filter")
                            EditorToolItem(Icons.Default.Brightness6, "Light")
                            EditorToolItem(Icons.Default.TextFields, "Text")
                            EditorToolItem(Icons.Default.Brush, "Draw")
                        }
                        
                        Spacer(Modifier.height(32.dp))
                        
                        Text("BRIGHTNESS", color = StarGray, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Slider(
                            value = 0.5f, 
                            onValueChange = {}, 
                            colors = SliderDefaults.colors(
                                thumbColor = CyberCyan,
                                activeTrackColor = CyberCyan,
                                inactiveTrackColor = Color.White.copy(0.1f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditorToolItem(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = StarWhite, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = StarGray, fontSize = 10.sp)
    }
}
