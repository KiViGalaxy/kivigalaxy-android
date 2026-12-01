package com.kivi.kivigalaxy.navigation

import android.content.Context
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.kivi.kivigalaxy.ui.auth.AuthScreen
import com.kivi.kivigalaxy.ui.avatar.AvatarBuilderScreen
import com.kivi.kivigalaxy.ui.core.CoreScreen
import com.kivi.kivigalaxy.ui.explore.ExploreScreen
import com.kivi.kivigalaxy.ui.galaxy.GalaxyHomeScreen
import com.kivi.kivigalaxy.ui.galaxy.GalaxyViewModel
import com.kivi.kivigalaxy.ui.galaxy.components.GalaxyMergeCelebration
import com.kivi.kivigalaxy.ui.nebula.nebulaNavGraph
import com.kivi.kivigalaxy.ui.profile.GalaxyProfileScreen
import com.kivi.kivigalaxy.ui.profile.OwnProfileScreen
import com.kivi.kivigalaxy.ui.profile.edit.EditProfileScreen
import com.kivi.kivigalaxy.ui.profile.settings.SettingsScreen
import com.kivi.kivigalaxy.ui.profile.social.FollowListMode
import com.kivi.kivigalaxy.ui.profile.social.FollowListScreen
import com.kivi.kivigalaxy.ui.search.SearchScreen
import com.kivi.kivigalaxy.ui.setup.ProfileSetupScreen
import com.kivi.kivigalaxy.ui.shared.SharedGalaxyScreen
import com.kivi.kivigalaxy.ui.signals.SignalsScreen
import com.kivi.kivigalaxy.ui.splash.SplashScreen
import com.kivi.kivigalaxy.ui.feed.MediaViewerScreen
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavGraph(
    navController: NavHostController,
    galaxyViewModel: GalaxyViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    
    // Show merge celebration when mutual follow detected
    val mergeTarget by galaxyViewModel.mergeEvent.collectAsStateWithLifecycle(initialValue = null)
    
    if (mergeTarget != null) {
        GalaxyMergeCelebration(
            myName = "You",
            theirName = mergeTarget!!,
            onDismiss = { galaxyViewModel.onMergeShown() }
        )
    }

    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = "splash"
        ) {
            composable("splash") {
                var destination by remember { mutableStateOf<String?>(null) }
                
                LaunchedEffect(Unit) {
                    val user = FirebaseAuth.getInstance().currentUser
                    if (user == null) {
                        destination = "auth"
                    } else {
                        val prefs = context.getSharedPreferences("kivigalaxy_prefs", Context.MODE_PRIVATE)
                        val isLocallyComplete = prefs.getBoolean("profile_complete_${user.uid}", false)
                        
                        if (isLocallyComplete) {
                            destination = "home"
                        } else {
                            FirebaseFirestore.getInstance().collection("users").document(user.uid)
                                .get(Source.DEFAULT)
                                .addOnSuccessListener { document ->
                                    val isComplete = document.getBoolean("profileComplete") == true
                                    if (isComplete) {
                                        prefs.edit().putBoolean("profile_complete_${user.uid}", true).apply()
                                    }
                                    destination = if (isComplete) "home" else "profile_setup"
                                }
                                .addOnFailureListener {
                                    destination = "home"
                                }
                        }
                    }
                }

                SplashScreen(destination = destination) { dest ->
                    navController.navigate(dest) {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }

            composable("auth") {
                AuthScreen { isNewUser ->
                    if (isNewUser) {
                        navController.navigate("profile_setup") {
                            popUpTo("auth") { inclusive = true }
                        }
                    } else {
                        navController.navigate("home") {
                            popUpTo("auth") { inclusive = true }
                        }
                    }
                }
            }

            composable("profile_setup") {
                ProfileSetupScreen(
                    onSetupComplete = {
                        navController.navigate("home") {
                            popUpTo("profile_setup") { inclusive = true }
                        }
                    }
                )
            }

            composable("home") {
                GalaxyHomeScreen(
                    viewModel = galaxyViewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onNavigateToSignals = { navController.navigate("signals") },
                    onNavigateToNebula = { navController.navigate("nebula") },
                    onNavigateToProfile = { uid -> 
                        if (uid == currentUserId) navController.navigate("own_profile")
                        else navController.navigate("galaxy_profile/$uid") 
                    },
                    onNavigateToMediaViewer = { url, postId ->
                        val encodedUrl = URLEncoder.encode(url, StandardCharsets.UTF_8.toString())
                        navController.navigate("media_viewer/$encodedUrl/$postId")
                    },
                    onLogout = {
                        val user = FirebaseAuth.getInstance().currentUser
                        if (user != null) {
                            context.getSharedPreferences("kivigalaxy_prefs", Context.MODE_PRIVATE)
                                .edit().remove("profile_complete_${user.uid}").apply()
                        }
                        navController.navigate("auth") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = "media_viewer/{url}/{postId}",
                arguments = listOf(
                    navArgument("url") { type = NavType.StringType },
                    navArgument("postId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val url = backStackEntry.arguments?.getString("url") ?: ""
                val postId = backStackEntry.arguments?.getString("postId") ?: ""
                MediaViewerScreen(
                    url = url,
                    postId = postId,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("own_profile") {
                OwnProfileScreen(
                    onEditProfile = { navController.navigate("edit_profile") },
                    onSettings = { navController.navigate("settings") },
                    onFollowers = { navController.navigate("followers/$currentUserId") },
                    onFollowing = { navController.navigate("following/$currentUserId") },
                    onAvatarBuilder = { navController.navigate("avatar_builder") },
                    onPostTap = { /* Navigate to post detail */ }
                )
            }

            composable("edit_profile") {
                EditProfileScreen(
                    onBack = { navController.popBackStack() },
                    onAvatarBuild = { navController.navigate("avatar_builder") }
                )
            }

            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onLogout = {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate("auth") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable("avatar_builder") {
                AvatarBuilderScreen(
                    onSave = { /* Saved via ViewModel */ },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "followers/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                FollowListScreen(
                    userId = userId,
                    mode = FollowListMode.FOLLOWERS,
                    onUserTap = { uid -> navController.navigate("galaxy_profile/$uid") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "following/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                FollowListScreen(
                    userId = userId,
                    mode = FollowListMode.FOLLOWING,
                    onUserTap = { uid -> navController.navigate("galaxy_profile/$uid") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("signals") {
                SignalsScreen(
                    onNavigateToGalaxy = { userId ->
                        navController.navigate("galaxy_profile/$userId")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("search") {
                SearchScreen(
                    onGalaxySelected = { galaxy ->
                        navController.navigate("galaxy_profile/${galaxy.userId}")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "galaxy_profile/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                GalaxyProfileScreen(
                    userId = userId,
                    onBack = { navController.popBackStack() },
                    onMessage = { uid ->
                        navController.navigate("nebula_direct/$uid")
                    },
                    onNavigateToProfile = { uid ->
                        if (uid == currentUserId) navController.navigate("own_profile")
                        else navController.navigate("galaxy_profile/$uid")
                    }
                )
            }

            nebulaNavGraph(
                navController = navController,
                onBack = { navController.popBackStack() }
            )

            composable("core") {
                CoreScreen()
            }

            composable(
                route = "shared_galaxy/{sharedGalaxyId}",
                arguments = listOf(navArgument("sharedGalaxyId") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("sharedGalaxyId") ?: ""
                SharedGalaxyScreen(
                    sharedGalaxyId = id,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
