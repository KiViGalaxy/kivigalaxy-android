package com.kivi.kivigalaxyapp.ui.avatar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import com.kivi.kivigalaxyapp.ui.avatar.components.*
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.theme.*

@Composable
fun AvatarBuilderScreen(
    existingConfig : AvatarConfig? = null,
    onSave         : (AvatarConfig) -> Unit,
    onBack         : () -> Unit,
    viewModel      : AvatarBuilderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(existingConfig) {
        existingConfig?.let { viewModel.loadConfig(it) }
    }

    Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
        HyperSpaceBackground(intensity = 0.5f)

        Column(modifier = Modifier.fillMaxSize()) {

            // ── TOP BAR ──────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind { drawRect(Color(0xCC050714)) }
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, null, tint = StarWhite)
                }
                Text(
                    "Build Your Avatar",
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp,
                    color      = StarWhite
                )
                TextButton(onClick = {
                    viewModel.save()
                    onSave(uiState.config)
                    onBack()
                }) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = CyberCyan, strokeWidth = 2.dp)
                    } else {
                        Text("Save", color = CyberCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ── LIVE PREVIEW ─────────────────────────────────────────
            AvatarOrbPreview(
                config   = uiState.config,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            // ── CATEGORY RAIL ─────────────────────────────────────────
            AvatarCategoryRail(
                selectedCategory = uiState.selectedCategory,
                onSelect         = { viewModel.selectCategory(it) }
            )

            // ── OPTIONS ───────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .drawBehind {
                        drawRoundRect(
                            Color(0xEE050714),
                            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                        )
                        drawRoundRect(
                            Color(0x22FFFFFF),
                            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                            style = Stroke(0.5.dp.toPx())
                        )
                    }
            ) {
                when (uiState.selectedCategory) {
                    AvatarCategory.SKIN       -> SkinOptionsPanel(uiState, viewModel)
                    AvatarCategory.FACE       -> FaceOptionsPanel(uiState, viewModel)
                    AvatarCategory.EYES       -> EyesOptionsPanel(uiState, viewModel)
                    AvatarCategory.HAIR       -> HairOptionsPanel(uiState, viewModel)
                    AvatarCategory.OUTFIT     -> OutfitOptionsPanel(uiState, viewModel)
                    AvatarCategory.ACCESSORIES-> AccessoriesPanel(uiState, viewModel)
                    AvatarCategory.SPACE_FX   -> SpaceFxPanel(uiState, viewModel)
                    AvatarCategory.ORB        -> OrbBackgroundPanel(uiState, viewModel)
                }
            }
        }
    }
}
