package com.kivi.kivigalaxyapp.ui.setup.steps

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kivi.kivigalaxyapp.ui.avatar.AvatarBuilderScreen
import com.kivi.kivigalaxyapp.ui.avatar.components.AvatarRenderer
import com.kivi.kivigalaxyapp.ui.setup.ProfileSetupViewModel
import com.kivi.kivigalaxyapp.ui.setup.SetupUiState
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.NebulaPurple

@Composable
fun Step2_PhotoAvatar(viewModel: ProfileSetupViewModel, uiState: SetupUiState) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val isSmallScreen = screenHeight < 700.dp

    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.uploadPhoto(it) }
    }

    val bannerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.uploadBanner(it) }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "avatar_loop")
    val rotation by infiniteTransition.animateFloat(
        0f, 360f, 
        infiniteRepeatable(tween(15000, easing = LinearEasing)), 
        label = "rotation"
    )
    val pulse by infiniteTransition.animateFloat(
        1f, 1.04f, 
        infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(if (isSmallScreen) 16.dp else 32.dp))

        // ── PREMIUM BANNER CUSTOMIZATION (TWITTER STYLE) ───────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isSmallScreen) 120.dp else 160.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0A1628))
                .border(1.dp, Color.White.copy(0.1f), RoundedCornerShape(20.dp))
                .clickable {
                    bannerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (uiState.bannerUrl != null) {
                AsyncImage(
                    model = uiState.bannerUrl,
                    contentDescription = "Profile Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Gradient overlay for premium feel
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.4f)))))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Wallpaper, "Add Banner", tint = CyberCyan.copy(0.5f), modifier = Modifier.size(32.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("UPLOAD NEURAL_BANNER", style = MaterialTheme.typography.labelSmall, color = CyberCyan.copy(0.6f), fontFamily = OrbitronFamily)
                }
            }
            
            // HUD corner brackets
            HUDBracketsSmall(Modifier.fillMaxSize())
        }

        // ── PROFILE PHOTO OVERLAP ───────────────────────────────────
        Box(
            modifier = Modifier
                .offset(y = (-50).dp)
                .size(if (isSmallScreen) 120.dp else 150.dp)
                .graphicsLayer { 
                    scaleX = pulse
                    scaleY = pulse
                },
            contentAlignment = Alignment.Center
        ) {
            // Rotating HUD Rings
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 1.5.dp.toPx()
                drawArc(
                    color = CyberCyan.copy(0.3f),
                    startAngle = rotation,
                    sweepAngle = 300f,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 20f)))
                )
            }

            // Core Avatar Container
            Box(
                modifier = Modifier
                    .size(if (isSmallScreen) 100.dp else 130.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0A1628))
                    .border(2.dp, Color(0xFF0A1628), CircleShape) // Padding border like Twitter
                    .border(1.dp, Brush.linearGradient(listOf(CyberCyan, NebulaPurple)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                when {
                    uiState.photoUrl != null ->
                        AsyncImage(
                            model = uiState.photoUrl, 
                            contentDescription = "Profile Photo",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    uiState.avatarConfig != null ->
                        AvatarRenderer(
                            config = uiState.avatarConfig,
                            modifier = Modifier.fillMaxSize(0.85f)
                        )
                    else ->
                        Icon(Icons.Default.AddAPhoto, "Add Photo", tint = CyberCyan, modifier = Modifier.size(32.dp))
                }
            }
        }

        Column(
            modifier = Modifier.offset(y = (-30).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "IDENTITY_GENESIS",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                fontFamily = OrbitronFamily,
                letterSpacing = 2.sp
            )
            
            Spacer(Modifier.height(8.dp))

            Text(
                "Customize your visual signature for the Galaxy.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(0.6f), 
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(24.dp))

            // ── PREMIUM SELECTION BUTTONS ──────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AvatarOptionCard(
                    icon     = Icons.Default.CameraAlt,
                    title    = "UPLOAD PHOTO",
                    isSelected = uiState.photoUrl != null,
                    modifier = Modifier.weight(1f),
                    onClick  = {
                        photoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )

                AvatarOptionCard(
                    icon     = Icons.Default.AutoAwesome,
                    title    = "CYBER AVATAR",
                    isSelected = uiState.avatarConfig != null,
                    modifier = Modifier.weight(1f),
                    onClick  = { viewModel.openAvatarBuilder() }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── AVATAR BUILDER OVERLAY ────────────────────────────────────
        if (uiState.showAvatarBuilder) {
            AvatarBuilderScreen(
                existingConfig = uiState.avatarConfig,
                onSave = { config ->
                    viewModel.saveAvatarConfig(config)
                },
                onBack = { viewModel.closeAvatarBuilder() }
            )
        }
    }
}

@Composable
fun AvatarOptionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    title: String, 
    isSelected: Boolean, 
    onClick: () -> Unit, 
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color(0x2000E5FF) else Color(0x08FFFFFF))
            .border(
                width = 1.dp,
                brush = if (isSelected) 
                    Brush.verticalGradient(listOf(CyberCyan, NebulaPurple)) 
                    else Brush.verticalGradient(listOf(Color.White.copy(0.1f), Color.White.copy(0.05f))),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) CyberCyan else Color.White.copy(0.5f),
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                title, 
                fontSize = 10.sp, 
                fontFamily = OrbitronFamily,
                color = if (isSelected) Color.White else Color.White.copy(0.6f),
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun HUDBracketsSmall(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val len = 8.dp.toPx()
        val thickness = 1.dp.toPx()
        val color = CyberCyan.copy(0.4f)
        
        // Top Left
        drawLine(color, Offset(8.dp.toPx(), 8.dp.toPx()), Offset(8.dp.toPx() + len, 8.dp.toPx()), thickness)
        drawLine(color, Offset(8.dp.toPx(), 8.dp.toPx()), Offset(8.dp.toPx(), 8.dp.toPx() + len), thickness)
        
        // Bottom Right
        drawLine(color, Offset(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()), Offset(size.width - 8.dp.toPx() - len, size.height - 8.dp.toPx()), thickness)
        drawLine(color, Offset(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()), Offset(size.width - 8.dp.toPx(), size.height - 8.dp.toPx() - len), thickness)
    }
}
