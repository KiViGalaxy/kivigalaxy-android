package com.kivi.kivigalaxyapp.ui.onboarding.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kivi.kivigalaxyapp.ui.onboarding.components.GlowButton
import com.kivi.kivigalaxyapp.ui.theme.CyberCyan
import com.kivi.kivigalaxyapp.ui.theme.KiviTypography
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun WelcomePage(
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(1f))
        
        Text(
            text = "KIVIGALAXY",
            style = KiviTypography.displayLarge.copy(color = CyberCyan),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Your personal universe of thoughts,\nmemories, and ideas.",
            style = KiviTypography.titleLarge.copy(color = StarWhite),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        GlowButton(
            text = "Begin Journey",
            onClick = onNext
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}
