package com.kivi.kivigalaxyapp.ui.onboarding.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.ui.onboarding.OnboardingViewModel
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlassCard
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun NameGalaxyPage(
    viewModel: OnboardingViewModel,
    onNext: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(64.dp))
        
        Text(
            text = "STEP 2:",
            style = KiviTypography.labelSmall
        )
        Text(
            text = "Name Your Universe",
            style = KiviTypography.headlineMedium
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "GALAXY DESIGNATION",
                    style = KiviTypography.labelSmall
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                BasicTextField(
                    value = state.galaxyName,
                    onValueChange = { viewModel.onGalaxyNameChanged(it) },
                    textStyle = KiviTypography.headlineMedium.copy(
                        color = CyberCyan,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(CyberCyan),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    ),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.Center) {
                            if (state.galaxyName.isEmpty()) {
                                Text(
                                    text = "Enter Name...",
                                    style = KiviTypography.headlineMedium.copy(
                                        color = StarGray.copy(alpha = 0.3f),
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Box(
                    modifier = Modifier
                        .height(2.dp)
                        .width(200.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, CyberCyan, Color.Transparent)
                            )
                        )
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        GlowButton(
            text = "Confirm Name",
            onClick = onNext
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}
