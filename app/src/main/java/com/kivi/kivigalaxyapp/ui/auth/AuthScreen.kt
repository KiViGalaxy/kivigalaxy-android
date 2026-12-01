package com.kivi.kivigalaxyapp.ui.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.kivi.kivigalaxyapp.ui.onboarding.components.HyperSpaceBackground

@Composable
fun AuthScreen(
    viewModel    : AuthViewModel = hiltViewModel(),
    onAuthSuccess: (isNewUser: Boolean) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.result
            if (account != null) {
                viewModel.handleGoogleResult(account)
            }
        } catch (e: Exception) {
            // Handle error or cancellation
        }
    }

    // Trigger Google Sign-In picker when ViewModel requests it
    LaunchedEffect(uiState.launchGooglePicker) {
        if (uiState.launchGooglePicker) {
            googleSignInLauncher.launch(viewModel.getGoogleSignInIntent())
            viewModel.onGooglePickerLaunched()
        }
    }

    LaunchedEffect(uiState.authSuccess) {
        if (uiState.authSuccess) {
            onAuthSuccess(uiState.isNewUser)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HyperSpaceBackground(intensity = 0.8f)

        AnimatedContent(
            targetState = uiState.currentScreen,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                (slideOutHorizontally { -it } + fadeOut())
            },
            label = "auth_screen"
        ) { screen ->
            when (screen) {
                com.kivi.kivigalaxyapp.ui.auth.AuthScreen.LANDING  -> AuthLandingScreen(
                    viewModel = viewModel,
                    onGoogleSignIn = { viewModel.signInWithGoogle() }
                )
                com.kivi.kivigalaxyapp.ui.auth.AuthScreen.LOGIN    -> LoginScreen(
                    viewModel = viewModel,
                    onGoogleSignIn = { viewModel.signInWithGoogle() }
                )
                com.kivi.kivigalaxyapp.ui.auth.AuthScreen.SIGNUP   -> SignUpScreen(
                    viewModel = viewModel,
                    onGoogleSignIn = { viewModel.signInWithGoogle() }
                )
                com.kivi.kivigalaxyapp.ui.auth.AuthScreen.FORGOT   -> ForgotPasswordScreen(viewModel)
            }
        }

        // Full-screen loading overlay
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().background(Color(0x88000000)),
                Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFF00E5FF),
                        modifier = Modifier.size(36.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.height(12.dp))
                    Text("Entering the galaxy...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(.7f))
                }
            }
        }

        // Error snackbar
        uiState.errorMessage?.let { error ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .navigationBarsPadding()
                    .drawBehind {
                        drawRoundRect(Color(0xCC1A0A2E),
                            cornerRadius = CornerRadius(14.dp.toPx()))
                        drawRoundRect(Color(0xFFFF5252).copy(.6f),
                            cornerRadius = CornerRadius(14.dp.toPx()),
                            style = Stroke(1.dp.toPx()))
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("⚠️", fontSize = 16.sp)
                    Text(error, style = MaterialTheme.typography.bodyMedium,
                        color = Color.White)
                    Spacer(Modifier.weight(1f))
                    Text("✕", color = Color(0xFFFF5252),
                        modifier = Modifier.clickable { viewModel.clearError() })
                }
            }
        }
    }
}
