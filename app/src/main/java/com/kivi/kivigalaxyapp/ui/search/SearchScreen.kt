package com.kivi.kivigalaxyapp.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxyapp.ui.search.components.*
import com.kivi.kivigalaxyapp.ui.theme.OrbitronFamily
import com.kivi.kivigalaxyapp.ui.theme.StarGray
import com.kivi.kivigalaxyapp.ui.theme.StarWhite

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = hiltViewModel(),
    onGalaxySelected: (PublicGalaxy) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050714))
    ) {
        HyperSpaceBackground(Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(52.dp))

            Text(
                text = "Explore Universes",
                style = MaterialTheme.typography.headlineMedium,
                color = StarWhite,
                fontFamily = OrbitronFamily,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(16.dp))

            SearchBar(
                query = uiState.query,
                hint = "Galaxy name, owner, vibe...",
                onQueryChange = { viewModel.onQueryChange(it) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(16.dp))

            VibeFilterRow(
                selectedVibe = uiState.selectedVibe,
                onVibeSelected = { viewModel.onVibeFilterChange(it) }
            )

            Spacer(Modifier.height(16.dp))

            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        repeat(5) { SearchResultSkeleton() }
                    }
                }
                uiState.results.isEmpty() && uiState.query.length >= 2 -> EmptySearchState()
                uiState.query.isEmpty() -> {
                    SuggestedGalaxies(
                        galaxies = uiState.suggestedGalaxies,
                        onSelect = onGalaxySelected
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.results, key = { it.userId }) { galaxy ->
                            SearchResultCard(galaxy = galaxy, onTap = { onGalaxySelected(galaxy) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestedGalaxies(
    galaxies: List<PublicGalaxy>,
    onSelect: (PublicGalaxy) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Trending Universes",
            style = MaterialTheme.typography.titleMedium,
            color = StarWhite,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            items(galaxies) { galaxy ->
                SearchResultCard(galaxy = galaxy, onTap = { onSelect(galaxy) })
            }
        }
    }
}

@Composable
fun EmptySearchState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🛸", fontSize = 48.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            "No galaxies found in this sector.",
            color = StarGray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SearchResultSkeleton() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .height(18.dp)
                    .background(Color.White.copy(alpha = 0.1f))
            )
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(12.dp)
                    .background(Color.White.copy(alpha = 0.05f))
            )
        }
    }
}
