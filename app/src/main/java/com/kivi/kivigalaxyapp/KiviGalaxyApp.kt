package com.kivi.kivigalaxyapp

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KiviGalaxyApp : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        initializeFirebase()
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }

    private fun initializeFirebase() {
        try {
            // Try to get the default instance (initialized by the plugin)
            FirebaseApp.getInstance()
        } catch (e: Exception) {
            // Fallback: Manual initialization for development 
            // This prevents the crash if google-services.json is missing
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:kivigalaxy:android:dev") // Placeholder
                .setProjectId("kivigalaxy-dev")              // Placeholder
                .build()
            FirebaseApp.initializeApp(this, options)
        }
    }
}
