package com.kivi.kivigalaxyapp.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.auth.components.CosmicTextField
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily

@Composable
fun ForgotPasswordScreen(viewModel: AuthViewModel) {
    var email by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon
            Text("🔭", fontSize = 52.sp)
            Spacer(Modifier.height(16.dp))

            Text("Lost in Space?",
                fontFamily = OrbitronFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                fontSize = 24.sp, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text("Enter your email and we'll send\na signal to reset your password",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(.5f), textAlign = TextAlign.Center)

            Spacer(Modifier.height(32.dp))

            if (!uiState.resetEmailSent) {
                CosmicTextField(value = email, onValueChange = { email = it },
                    label = "Your email", icon = "📡",
                    keyboardType = KeyboardType.Email)

                Spacer(Modifier.height(24.dp))

                GlowButton(
                    text    = "Send Reset Signal",
                    onClick = { viewModel.sendPasswordReset(email) },
                    enabled = email.isNotEmpty(),
                    modifier= Modifier.fillMaxWidth()
                )
            } else {
                // Success state
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRoundRect(Color(0xFF00E5FF).copy(.08f),
                            cornerRadius = CornerRadius(16.dp.toPx()))
                        drawRoundRect(Color(0xFF00E5FF).copy(.3f),
                            cornerRadius = CornerRadius(16.dp.toPx()),
                            style = Stroke(1.dp.toPx()))
                    }
                    .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("✓", fontSize = 32.sp, color = Color(0xFF00E5FF))
                        Spacer(Modifier.height(8.dp))
                        Text("Signal sent! Check your inbox.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White, textAlign = TextAlign.Center)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            TextButton(onClick = { viewModel.navigateTo(AuthScreen.LOGIN) }) {
                Text("← Back to landing",
                    color = Color(0xFF00E5FF).copy(.7f))
            }
        }
    }
}
