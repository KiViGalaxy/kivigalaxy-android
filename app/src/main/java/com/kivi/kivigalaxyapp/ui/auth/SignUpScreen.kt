package com.kivi.kivigalaxyapp.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.auth.components.CosmicTextField
import com.kivi.kivigalaxyapp.ui.auth.components.GoogleSignInButton
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily

@Composable
fun SignUpScreen(
    viewModel: AuthViewModel,
    onGoogleSignIn: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm  by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    val passwordError = if (confirm.isNotEmpty() && password != confirm)
        "Transmissions don't match" else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(60.dp))

        Text("Join the Universe",
            fontFamily = OrbitronFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            fontSize = 26.sp, color = Color.White)
        Text("Create your galaxy account",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(.5f))

        Spacer(Modifier.height(40.dp))

        GoogleSignInButton(
            onClick = onGoogleSignIn,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HorizontalDivider(Modifier.weight(1f), color = Color(0x33FFFFFF), thickness = .5.dp)
            Text("or", color = Color.White.copy(.4f), fontSize = 13.sp)
            HorizontalDivider(Modifier.weight(1f), color = Color(0x33FFFFFF), thickness = .5.dp)
        }

        Spacer(Modifier.height(20.dp))

        CosmicTextField(value = email, onValueChange = { email = it },
            label = "Email address", icon = "📡",
            keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(14.dp))

        CosmicTextField(value = password, onValueChange = { password = it },
            label = "Create password", icon = "🔑",
            isPassword = true, showPassword = showPass,
            onTogglePass = { showPass = !showPass })
        Spacer(Modifier.height(14.dp))

        CosmicTextField(value = confirm, onValueChange = { confirm = it },
            label = "Confirm password", icon = "🛡",
            isPassword = true, showPassword = showPass,
            onTogglePass = { showPass = !showPass },
            errorMessage = passwordError)

        // Password strength indicator
        if (password.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            PasswordStrengthBar(password = password)
        }

        Spacer(Modifier.height(28.dp))

        GlowButton(
            text = "Launch into Universe",
            onClick = { viewModel.signUp(email, password) },
            enabled = email.isNotEmpty() && password.length >= 6
                && password == confirm,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        TextButton(onClick = { viewModel.navigateTo(AuthScreen.LOGIN) }) {
            Text("Already orbiting? Sign in", color = Color(0xFF00E5FF).copy(.8f))
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun PasswordStrengthBar(password: String) {
    val strength = when {
        password.length >= 12 && password.any { it.isDigit() }
            && password.any { !it.isLetterOrDigit() } -> 3
        password.length >= 8  && password.any { it.isDigit() } -> 2
        password.length >= 6  -> 1
        else -> 0
    }
    val labels = listOf("Weak Signal","Medium Orbit","Strong Force","Supernova")
    val colors = listOf(Color(0xFFFF5252),Color(0xFFFFD740),
        Color(0xFF69F0AE),Color(0xFF00E5FF))

    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (0..3).forEach { i ->
                Box(modifier = Modifier
                    .weight(1f).height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (i <= strength) colors[strength]
                        else Color(0x33FFFFFF)))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(labels[strength], fontSize = 11.sp, color = colors[strength])
    }
}
