package com.kivi.kivigalaxyapp.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.ui.auth.components.CosmicTextField
import com.kivi.kivigalaxyapp.ui.auth.components.GoogleSignInButton
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onGoogleSignIn: () -> Unit
) {
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(60.dp))

        Text("Welcome Back",
            fontFamily = OrbitronFamily, fontWeight = FontWeight.Bold,
            fontSize = 26.sp, color = Color.White)
        Text("Re-enter your galaxy",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(.5f))

        Spacer(Modifier.height(40.dp))

        // Google option
        GoogleSignInButton(
            onClick = onGoogleSignIn,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        // Divider
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HorizontalDivider(Modifier.weight(1f), color = Color(0x33FFFFFF), thickness = .5.dp)
            Text("or", color = Color.White.copy(.4f), fontSize = 13.sp)
            HorizontalDivider(Modifier.weight(1f), color = Color(0x33FFFFFF), thickness = .5.dp)
        }

        Spacer(Modifier.height(20.dp))

        // Email field
        CosmicTextField(
            value        = email,
            onValueChange= { email = it },
            label        = "Email",
            icon         = "📡",
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(14.dp))

        // Password field
        CosmicTextField(
            value         = password,
            onValueChange = { password = it },
            label         = "Password",
            icon          = "🔑",
            isPassword    = true,
            showPassword  = showPass,
            onTogglePass  = { showPass = !showPass }
        )

        Spacer(Modifier.height(10.dp))

        // Forgot password
        Text("Forgot your coordinates?",
            style    = MaterialTheme.typography.bodyMedium,
            color    = Color(0xFF00E5FF).copy(.8f),
            modifier = Modifier
                .align(Alignment.End)
                .clickable { viewModel.navigateTo(AuthScreen.FORGOT) })

        Spacer(Modifier.height(28.dp))

        GlowButton(
            text     = "Enter Galaxy",
            onClick  = { viewModel.signIn(email, password) },
            enabled  = email.isNotEmpty() && password.length >= 6,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        TextButton(onClick = { viewModel.navigateTo(AuthScreen.SIGNUP) }) {
            Text("New to the universe? Create galaxy",
                color = Color(0xFF00E5FF).copy(.8f))
        }

        Spacer(Modifier.height(32.dp))
    }
}
