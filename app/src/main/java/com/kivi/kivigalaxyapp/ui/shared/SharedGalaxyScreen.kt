package com.kivi.kivigalaxyapp.ui.shared

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.ui.galaxy.components.GalaxyCanvas
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun SharedGalaxyScreen(
    sharedGalaxyId: String,
    onBack: () -> Unit,
    viewModel: SharedGalaxyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(sharedGalaxyId) {
        viewModel.loadSharedGalaxy(sharedGalaxyId)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HyperSpaceBackground(modifier = Modifier.fillMaxSize())

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.Cyan)
            }
        } else {
            uiState.galaxy?.let { galaxy ->
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = StarWhite)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = galaxy.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = StarWhite,
                            fontFamily = OrbitronFamily
                        )
                    }

                    GalaxyCanvas(
                        elements = galaxy.elements,
                        onElementTap = { /* Handle element selection */ },
                        onElementDrag = { id, x, y ->
                            // Elements in shared galaxy can be moved by both
                        }
                    )
                }
            }
        }
    }
}
