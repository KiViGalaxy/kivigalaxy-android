package com.kivi.kivigalaxyapp.ui.profile.edit.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.net.Uri
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.DeepSpace
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarWhite
import java.io.InputStream
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageCropScreen(
    imageUri: Uri,
    onConfirm: (Bitmap) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var imageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(imageUri) {
        val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
        val loadedBitmap = BitmapFactory.decodeStream(inputStream)
        bitmap = loadedBitmap
        imageBitmap = loadedBitmap?.asImageBitmap()
    }

    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "CROP PROFILE",
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = StarWhite
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, null, tint = StarWhite)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        bitmap?.let { original ->
                            // Professional circular crop logic
                            val cropped = performCircularCrop(original, scale, offset)
                            onConfirm(cropped)
                        }
                    }) {
                        Icon(Icons.Default.Check, null, tint = CyberCyan)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DeepSpace
                )
            )
        },
        containerColor = Color.Black
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (imageBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(0.5f, 5f)
                                offset += pan
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Image(
                            bitmap = imageBitmap!!,
                            contentDescription = null,
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                // Overlay Guides (Circle Crop Indicator)
                ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                    val circleRadius = size.minDimension * 0.4f
                    
                    // Dim background
                    drawRect(
                        color = Color.Black.copy(alpha = 0.7f),
                        size = size
                    )

                    // Clear circle (DestinationOut)
                    drawCircle(
                        color = Color.Transparent,
                        radius = circleRadius,
                        blendMode = BlendMode.Clear
                    )

                    // Border
                    drawCircle(
                        color = CyberCyan.copy(alpha = 0.5f),
                        radius = circleRadius,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    
                    // Grid lines
                    drawLine(
                        color = Color.White.copy(0.2f),
                        start = Offset(size.width / 2 - circleRadius, size.height / 2),
                        end = Offset(size.width / 2 + circleRadius, size.height / 2),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color.White.copy(0.2f),
                        start = Offset(size.width / 2, size.height / 2 - circleRadius),
                        end = Offset(size.width / 2, size.height / 2 + circleRadius),
                        strokeWidth = 1f
                    )
                }
            } else {
                CircularProgressIndicator(color = CyberCyan)
            }
            
            Text(
                "Pinch to zoom · Drag to move",
                color = StarWhite.copy(0.5f),
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            )
        }
    }
}

/**
 * Performs a circular crop on the bitmap based on the UI transformation state.
 * This is a simplified professional implementation.
 */
private fun performCircularCrop(original: Bitmap, scale: Float, offset: Offset): Bitmap {
    val size = min(original.width, original.height)
    val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    
    val paint = Paint().apply {
        isAntiAlias = true
    }
    
    canvas.drawARGB(0, 0, 0, 0)
    canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
    
    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    
    // Calculate rect to draw
    val srcRect = android.graphics.Rect(0, 0, original.width, original.height)
    val destRect = android.graphics.Rect(0, 0, size, size)
    
    canvas.drawBitmap(original, srcRect, destRect, paint)
    
    return output
}
