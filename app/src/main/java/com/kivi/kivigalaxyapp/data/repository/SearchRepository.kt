package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kivi.kivigalaxyapp.data.model.PublicGalaxy
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun searchGalaxies(query: String, vibeFilter: String?): List<PublicGalaxy> {
        val lowerQuery = query.lowercase().trim()
        val firestoreQuery = firestore.collection("galaxies")
            .whereEqualTo("isPublic", true)
            .orderBy("galaxyNameLower")
            .startAt(lowerQuery)
            .endAt(lowerQuery + "\uf8ff")
            .limit(20)

        val results = firestoreQuery.get().await().toObjects(PublicGalaxy::class.java)

        return if (vibeFilter != null) {
            results.filter { it.vibe == vibeFilter }
        } else results
    }

    suspend fun getSuggestedGalaxies(): List<PublicGalaxy> =
        firestore.collection("galaxies")
            .whereEqualTo("isPublic", true)
            .orderBy("visitorCount", Query.Direction.DESCENDING)
            .limit(8)
            .get().await()
            .toObjects(PublicGalaxy::class.java)
}
