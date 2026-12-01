package com.kivi.kivigalaxyapp.ui.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.hilt.navigation.compose.hiltViewModel
import com.kivi.kivigalaxyapp.ui.onboarding.components.GalaxyBackground
import com.kivi.kivigalaxyapp.ui.onboarding.pages.GalaxyCreationPage
import com.kivi.kivigalaxyapp.ui.onboarding.pages.NameGalaxyPage
import com.kivi.kivigalaxyapp.ui.onboarding.pages.VibeSelectPage
import com.kivi.kivigalaxyapp.ui.onboarding.pages.WelcomePage
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                OnboardingViewModel.OnboardingEvent.FinishOnboarding -> onFinish()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Shared Background with Parallax
        GalaxyBackground(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Parallax effect: background moves slower than the content
                    val pageOffset = pagerState.currentPageOffsetFraction
                    translationX = -pageOffset * size.width * 0.3f
                }
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = false // We'll control via buttons for a more directed flow
        ) { page ->
            when (page) {
                0 -> WelcomePage(
                    onNext = {
                        scope.launch { pagerState.animateScrollToPage(1) }
                    }
                )
                1 -> NameGalaxyPage(
                    viewModel = viewModel,
                    onNext = {
                        scope.launch { pagerState.animateScrollToPage(2) }
                    }
                )
                2 -> VibeSelectPage(
                    viewModel = viewModel,
                    onNext = {
                        scope.launch { pagerState.animateScrollToPage(3) }
                    }
                )
                3 -> GalaxyCreationPage(
                    viewModel = viewModel,
                    onBack = {
                        scope.launch { pagerState.animateScrollToPage(2) }
                    },
                    onNext = { viewModel.onCompleteOnboarding() }
                )
            }
        }
    }
}
