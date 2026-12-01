package com.kivi.kivigalaxyapp.data.repository

import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import com.kivi.kivigalaxyapp.ui.explore.GeoHashUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExploreRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val fusedLocationClient: FusedLocationProviderClient,
    @ApplicationContext private val context: Context
) {
    // Mock data for demo purposes
    private val demoGalaxies = listOf(
        PublicGalaxy(
            userId = "demo_1",
            galaxyName = "Andromeda II",
            ownerName = "Nova",
            vibe = "Futuristic",
            energyPoints = 950,
            elementCount = 12,
            visitorCount = 120,
            latitude = 28.6139,
            longitude = 77.2090,
            geoHash = "ttnf"
        ),
        PublicGalaxy(
            userId = "demo_2",
            galaxyName = "Cyber Nebula",
            ownerName = "Rex",
            vibe = "Neon",
            energyPoints = 720,
            elementCount = 8,
            visitorCount = 85,
            latitude = 28.6200,
            longitude = 77.2100,
            geoHash = "ttnf"
        ),
        PublicGalaxy(
            userId = "demo_3",
            galaxyName = "Starlight Void",
            ownerName = "Luna",
            vibe = "Minimalist",
            energyPoints = 450,
            elementCount = 5,
            visitorCount = 40,
            latitude = 28.6100,
            longitude = 77.2000,
            geoHash = "ttnf"
        )
    )

    fun observePublicGalaxy(userId: String): Flow<PublicGalaxy?> {
        if (userId.isBlank()) return flowOf(null)
        
        return callbackFlow {
            val listener = firestore.collection("galaxies").document(userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    trySend(snapshot?.toObject(PublicGalaxy::class.java))
                }
            awaitClose { listener.remove() }
        }
    }

    suspend fun getTrendingGalaxies(limit: Int): List<PublicGalaxy> {
        return try {
            val result = firestore.collection("galaxies")
                .whereEqualTo("isPublic", true)
                .orderBy("energyPoints", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get().await()
                .toObjects(PublicGalaxy::class.java)
            
            if (result.isEmpty()) demoGalaxies else result
        } catch (e: Exception) {
            demoGalaxies
        }
    }

    suspend fun getSuggestedUsers(): List<PublicGalaxy> {
        return getTrendingGalaxies(10)
    }

    suspend fun getNearbyGalaxies(lat: Double, lng: Double, radiusKm: Double): List<PublicGalaxy> {
        return try {
            // Simplified nearby logic: get all public and filter locally for demo
            // In production, use GeoHash queries
            val allPublic = firestore.collection("galaxies")
                .whereEqualTo("isPublic", true)
                .get().await()
                .toObjects(PublicGalaxy::class.java)
            
            val result = allPublic.filter { 
                GeoHashUtils.distanceKm(lat, lng, it.latitude, it.longitude) <= radiusKm
            }
            
            if (result.isEmpty()) demoGalaxies else result
        } catch (e: Exception) {
            demoGalaxies
        }
    }

    suspend fun getLastKnownLocation(): Pair<Double, Double>? {
        return try {
            val location = fusedLocationClient.lastLocation.await()
            location?.let { it.latitude to it.longitude }
        } catch (e: SecurityException) {
            null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getGalaxiesByVibe(vibe: String, limit: Int): List<PublicGalaxy> {
        return try {
            val result = firestore.collection("galaxies")
                .whereEqualTo("isPublic", true)
                .whereEqualTo("vibe", vibe)
                .orderBy("energyPoints", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get().await()
                .toObjects(PublicGalaxy::class.java)
            
            if (result.isEmpty()) demoGalaxies.filter { it.vibe == vibe || it.userId == "demo_1" } else result
        } catch (e: Exception) {
            demoGalaxies.filter { it.vibe == vibe || it.userId == "demo_1" }
        }
    }

    suspend fun getSuggestedByInterests(interests: List<String>, limit: Int): List<PublicGalaxy> {
        return try {
            // Find galaxies that share at least one interest
            if (interests.isEmpty()) return getTrendingGalaxies(limit)
            
            val result = firestore.collection("galaxies")
                .whereEqualTo("isPublic", true)
                .whereArrayContainsAny("interests", interests)
                .limit(limit.toLong())
                .get().await()
                .toObjects(PublicGalaxy::class.java)
                
            if (result.isEmpty()) getTrendingGalaxies(limit) else result
        } catch (e: Exception) {
            getTrendingGalaxies(limit)
        }
    }

    suspend fun recordVisit(galaxyOwnerId: String) {
        if (galaxyOwnerId.isBlank() || galaxyOwnerId.startsWith("demo_")) return
        firestore.collection("galaxies").document(galaxyOwnerId)
            .update("visitorCount", FieldValue.increment(1)).await()
    }

    suspend fun dropReaction(toUserId: String, fromUserId: String, emoji: String) {
        if (toUserId.isBlank() || toUserId.startsWith("demo_")) return
        firestore.collection("galaxies")
            .document(toUserId)
            .collection("reactions")
            .add(mapOf(
                "emoji" to emoji,
                "fromUserId" to fromUserId,
                "timestamp" to FieldValue.serverTimestamp()
            )).await()
    }

    suspend fun getCurrentUserVibe(userId: String): String {
        if (userId.isBlank()) return "Futuristic"
        return try {
            firestore.collection("galaxies").document(userId)
                .get().await()
                .getString("vibe") ?: "Futuristic"
        } catch (e: Exception) {
            "Futuristic"
        }
    }
}
