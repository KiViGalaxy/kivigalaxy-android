package com.kivi.kivigalaxyapp.ui.setup.steps

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.kivi.kivigalaxyapp.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.setup.ProfileSetupViewModel
import com.kivi.kivigalaxyapp.ui.setup.SetupUiState
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun Step7_Completion(viewModel: ProfileSetupViewModel, uiState: SetupUiState) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val isSmallScreen = screenHeight < 700.dp

    val t = rememberInfiniteTransition(label = "completion_loop")
    
    // Entrance Animations
    val contentAlpha = remember { Animatable(0f) }
    val contentScale = remember { Animatable(0.9f) }
    
    // Looping Animations
    val pulse by t.animateFloat(1f, 1.05f, infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Reverse), label = "pulse")
    val scanY by t.animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "scan")
    val orbitRotation by t.animateFloat(0f, 360f, infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "orbit")
    
    // Staggered Text Animations
    val text1Alpha = remember { Animatable(0f) }
    val text2Alpha = remember { Animatable(0f) }
    val text3Alpha = remember { Animatable(0f) }
    val pillsAlpha = remember { Animatable(0f) }
    val buttonAlpha = remember { Animatable(0f) }

    val burst = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { contentAlpha.animateTo(1f, tween(1200)) }
        launch { contentScale.animateTo(1f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow)) }
        launch { 
            delay(400)
            burst.animateTo(1f, tween(1500, easing = EaseOutExpo))
        }
        
        // Staggered sequence
        launch { delay(600); text1Alpha.animateTo(1f, tween(800)) }
        launch { delay(900); text2Alpha.animateTo(1f, tween(800)) }
        launch { delay(1200); text3Alpha.animateTo(1f, tween(800)) }
        launch { delay(1500); pillsAlpha.animateTo(1f, tween(800)) }
        launch { delay(2000); buttonAlpha.animateTo(1f, tween(800)) }
        
        viewModel.completeSetup()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020408)),
        contentAlignment = Alignment.Center
    ) {
        // 1. Dynamic Starfield
        StarfieldBackground()

        // 2. HUD Scanlines & Grid
        Canvas(modifier = Modifier.fillMaxSize().alpha(0.1f)) {
            val step = 40.dp.toPx()
            for (x in 0..(size.width / step).toInt()) {
                drawLine(Color(0xFF00E5FF), Offset(x * step, 0f), Offset(x * step, size.height), 0.5.dp.toPx())
            }
            for (y in 0..(size.height / step).toInt()) {
                drawLine(Color(0xFF00E5FF), Offset(0f, y * step), Offset(size.width, y * step), 0.5.dp.toPx())
            }
            
            // Scanner
            val yPos = size.height * scanY
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.5f to Color(0xFF00E5FF).copy(0.2f),
                    1f to Color.Transparent
                ),
                topLeft = Offset(0f, yPos - 40.dp.toPx()),
                size = Size(size.width, 80.dp.toPx())
            )
        }

        // 3. Particle Burst Effect
        ParticleBurst(burst.value)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(if (isSmallScreen) 20.dp else 40.dp))

            // Futuristic Core Unit
            Box(
                modifier = Modifier
                    .size(if (isSmallScreen) 180.dp else 220.dp)
                    .graphicsLayer { 
                        scaleX = contentScale.value
                        scaleY = contentScale.value
                        alpha = contentAlpha.value
                    },
                contentAlignment = Alignment.Center
            ) {
                // HUD Brackets (Corners)
                HUDBrackets(Modifier.size(if (isSmallScreen) 160.dp else 200.dp))

                // Rotating Energy Rings
                Canvas(modifier = Modifier.size(if (isSmallScreen) 140.dp else 180.dp)) {
                    val strokeWidth = 2.dp.toPx()
                    // Cyan Ring
                    drawArc(
                        color = Color(0xFF00E5FF).copy(0.4f),
                        startAngle = orbitRotation,
                        sweepAngle = 60f,
                        useCenter = false,
                        style = Stroke(strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF00E5FF).copy(0.4f),
                        startAngle = orbitRotation + 180f,
                        sweepAngle = 60f,
                        useCenter = false,
                        style = Stroke(strokeWidth, cap = StrokeCap.Round)
                    )
                    
                    // Purple Ring (Counter)
                    drawArc(
                        color = Color(0xFF7B2FFF).copy(0.5f),
                        startAngle = -orbitRotation * 1.5f,
                        sweepAngle = 100f,
                        useCenter = false,
                        style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round),
                        size = size * 0.85f,
                        topLeft = Offset(size.width * 0.075f, size.height * 0.075f)
                    )
                }

                // Central Avatar / Logo
                Box(
                    modifier = Modifier
                        .size((if (isSmallScreen) 90.dp else 110.dp) * pulse)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFF00E5FF).copy(0.2f), Color.Transparent)
                                ),
                                radius = size.minDimension * 0.8f
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_kivigalaxy_roundic),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .size(if (isSmallScreen) 70.dp else 90.dp)
                            .clip(RoundedCornerShape(100))
                            .border(1.dp, Color(0xFF00E5FF).copy(0.5f), RoundedCornerShape(100))
                    )
                }
            }

            Spacer(Modifier.height(if (isSmallScreen) 30.dp else 50.dp))

            // Text Segment 1: Status
            Text(
                "CONNECTED TO KIVI_GALAXY_CORE",
                modifier = Modifier.alpha(text1Alpha.value),
                style = TextStyle(
                    fontFamily = OrbitronFamily,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    color = Color(0xFF00E5FF),
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(Modifier.height(8.dp))

            // Text Segment 2: Headline
            Text(
                "GENESIS COMPLETE",
                modifier = Modifier
                    .alpha(text2Alpha.value)
                    .graphicsLayer { translationY = (1f - text2Alpha.value) * 15f },
                style = TextStyle(
                    fontFamily = OrbitronFamily,
                    fontSize = if (isSmallScreen) 26.sp else 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFF00E5FF))),
                    textAlign = TextAlign.Center
                )
            )

            Spacer(Modifier.height(12.dp))

            // Text Segment 3: Subtext
            Text(
                "Welcome, ${uiState.displayName}. Your digital constellation is now fully synchronized with the Kivi Universe.",
                modifier = Modifier.alpha(text3Alpha.value),
                style = TextStyle(
                    color = Color.White.copy(0.7f),
                    fontSize = if (isSmallScreen) 13.sp else 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            )

            Spacer(Modifier.height(if (isSmallScreen) 24.dp else 40.dp))

            // Summary Info
            Row(
                modifier = Modifier.alpha(pillsAlpha.value),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassPill("${uiState.selectedInterests.size} NODES")
                GlassPill(uiState.selectedVibe.uppercase())
                GlassPill("${uiState.followedDuringSetup.size} ORBITS")
            }

            Spacer(Modifier.height(if (isSmallScreen) 36.dp else 60.dp))

            // Final Action
            Box(modifier = Modifier.alpha(buttonAlpha.value)) {
                GlowButton(
                    text = "ENTER THE VOID",
                    onClick = { viewModel.navigateToHome() }
                )
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun StarfieldBackground() {
    val stars = remember { List(100) { Offset(Random.nextFloat(), Random.nextFloat()) to Random.nextFloat() } }
    val t = rememberInfiniteTransition(label = "stars")
    val blink by t.animateFloat(0.3f, 1f, infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = "blink")

    Canvas(modifier = Modifier.fillMaxSize()) {
        stars.forEach { (pos, speed) ->
            drawCircle(
                color = Color.White.copy(alpha = blink * speed),
                radius = (1f + speed).dp.toPx(),
                center = Offset(pos.x * size.width, pos.y * size.height)
            )
        }
    }
}

@Composable
fun HUDBrackets(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val len = 16.dp.toPx()
        val thickness = 1.5.dp.toPx()
        val color = Color(0xFF00E5FF).copy(0.6f)
        
        // Top Left
        drawLine(color, Offset(0f, 0f), Offset(len, 0f), thickness)
        drawLine(color, Offset(0f, 0f), Offset(0f, len), thickness)
        
        // Top Right
        drawLine(color, Offset(size.width, 0f), Offset(size.width - len, 0f), thickness)
        drawLine(color, Offset(size.width, 0f), Offset(size.width, len), thickness)
        
        // Bottom Left
        drawLine(color, Offset(0f, size.height), Offset(len, size.height), thickness)
        drawLine(color, Offset(0f, size.height), Offset(0f, size.height - len), thickness)
        
        // Bottom Right
        drawLine(color, Offset(size.width, size.height), Offset(size.width - len, size.height), thickness)
        drawLine(color, Offset(size.width, size.height), Offset(size.width, size.height - len), thickness)
    }
}

@Composable
fun ParticleBurst(progress: Float) {
    if (progress <= 0f || progress >= 1f) return
    Canvas(modifier = Modifier.fillMaxSize()) {
        val count = 80
        repeat(count) { i ->
            val angle = (i.toFloat() / count) * 2 * Math.PI
            val distance = size.minDimension * 0.5f * progress * (0.8f + (i % 5) * 0.1f)
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val color = when(i % 3) {
                0 -> Color(0xFF00E5FF)
                1 -> Color(0xFF7B2FFF)
                else -> Color.White
            }
            drawCircle(
                color = color.copy(alpha),
                radius = 1.2.dp.toPx(),
                center = Offset(
                    size.width/2 + (distance * cos(angle)).toFloat(),
                    size.height/2 + (distance * sin(angle)).toFloat()
                )
            )
        }
    }
}

@Composable
fun GlassPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(0.07f))
            .border(0.5.dp, Color(0xFF00E5FF).copy(0.4f), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 9.sp,
            fontFamily = OrbitronFamily,
            letterSpacing = 1.sp
        )
    }
}
