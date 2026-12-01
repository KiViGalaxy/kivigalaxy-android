package com.kivi.kivigalaxyapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.kivi.kivigalaxyapp.navigation.AppNavGraph
import com.kivi.kivigalaxyapp.ui.theme.KiviGalaxyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enabling edge-to-edge for a modern, immersive look
        enableEdgeToEdge()
        
        setContent {
            KiviGalaxyTheme {
                val navController = rememberNavController()
                AppNavGraph(navController = navController)
            }
        }
    }
}
