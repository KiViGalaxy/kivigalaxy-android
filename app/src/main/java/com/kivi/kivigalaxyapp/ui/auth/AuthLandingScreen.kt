package com.kivi.kivigalaxyapp.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kivi.kivigalaxyapp.R
import com.kivi.kivigalaxyapp.ui.auth.components.GoogleSignInButton
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily

@Composable
fun AuthLandingScreen(
    viewModel: AuthViewModel,
    onGoogleSignIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.weight(1f))

        // Logo section
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Mini orb
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .drawBehind {
                        repeat(3) { i ->
                            drawCircle(Color(0xFF00E5FF).copy((.15f - i * .04f)),
                                size.minDimension * (.6f + i * .15f))
                        }
                        drawCircle(Color(0xFF0A1628))
                        drawCircle(Color(0xFF00E5FF).copy(.3f),
                            style = Stroke(1.5.dp.toPx()))
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_kivigalaxy_roundic),
                    contentDescription = "KiviGalaxy Logo",
                    modifier = Modifier
                        .size(120.dp)
                )
            }

            Spacer(Modifier.height(40.dp))



            Text("KiviGalaxy",
                fontFamily = OrbitronFamily, fontWeight = FontWeight.Bold,
                fontSize = 30.sp, color = Color.White)

            Spacer(Modifier.height(8.dp))

            Text("Your personal universe awaits",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(.6f),
                textAlign = TextAlign.Center)
        }

        Spacer(Modifier.weight(1f))

        // CTAs
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Continue with Google
            GoogleSignInButton(
                onClick = onGoogleSignIn,
                modifier = Modifier.fillMaxWidth()
            )

            // Create account
            GlowButton(
                text     = "Create Your Galaxy",
                onClick  = { viewModel.navigateTo(AuthScreen.SIGNUP) },
                modifier = Modifier.fillMaxWidth()
            )

            // Already have account
            TextButton(
                onClick  = { viewModel.navigateTo(AuthScreen.LOGIN) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Already in the galaxy? Sign in",
                    color = Color(0xFF00E5FF).copy(.8f),
                    style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Terms
        Text(
            "By continuing, you agree to our Terms of Service\nand Privacy Policy",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(.3f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )
    }
}
