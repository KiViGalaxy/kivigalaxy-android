package com.kivi.kivigalaxyapp.ui.nebula

import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.kivi.kivigalaxyapp.ui.nebula.channel.NebulaChannelScreen
import com.kivi.kivigalaxyapp.ui.nebula.group.CreateGroupScreen
import com.kivi.kivigalaxyapp.ui.nebula.hub.TransmissionHubScreen
import com.kivi.kivigalaxyapp.ui.nebula.hub.TransmissionHubViewModel

fun NavGraphBuilder.nebulaNavGraph(
    navController: NavController,
    onBack: () -> Unit
) {
    navigation(
        startDestination = "nebula_hub",
        route = "nebula"
    ) {
        composable("nebula_hub") {
            TransmissionHubScreen(
                onOpenChat = { conversationId ->
                    navController.navigate("nebula_channel/$conversationId")
                },
                onNewChat = {
                    navController.navigate("nebula_create_group")
                },
                onBack = onBack
            )
        }

        composable(
            route = "nebula_channel/{conversationId}",
            arguments = listOf(
                navArgument("conversationId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getString("conversationId") ?: return@composable
            NebulaChannelScreen(
                conversationId = conversationId,
                onBack = { navController.popBackStack() },
                onViewProfile = { userId ->
                    navController.navigate("galaxy_profile/$userId")
                }
            )
        }

        composable("nebula_create_group") {
            CreateGroupScreen(
                onGroupCreated = { conversationId ->
                    navController.navigate("nebula_channel/$conversationId") {
                        popUpTo("nebula_create_group") { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Direct shortcut from profile: resolve conversation then navigate
        composable(
            route = "nebula_direct/{userId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
            val viewModel: TransmissionHubViewModel = hiltViewModel()
            
            LaunchedEffect(userId) {
                viewModel.openDirectChat(userId) { conversationId ->
                    navController.navigate("nebula_channel/$conversationId") {
                        popUpTo("nebula_direct/$userId") { inclusive = true }
                    }
                }
            }
        }
    }
}
