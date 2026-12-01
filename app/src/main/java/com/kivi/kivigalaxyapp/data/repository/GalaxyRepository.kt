package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kivi.kivigalaxyapp.data.model.Galaxy
import com.kivi.kivigalaxyapp.data.model.GalaxyElement
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GalaxyRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val userId get() = auth.currentUser?.uid ?: ""

    fun observeGalaxy(): Flow<Galaxy> {
        if (userId.isBlank()) return flowOf(Galaxy())
        
        return callbackFlow {
            val listener = firestore
                .collection("galaxies")
                .document(userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        return@addSnapshotListener
                    }
                    snapshot?.toObject(Galaxy::class.java)?.let { trySend(it) }
                }
            awaitClose { listener.remove() }
        }
    }

    suspend fun addElement(element: GalaxyElement) {
        if (userId.isBlank()) return
        
        firestore
            .collection("galaxies")
            .document(userId)
            .collection("elements")
            .document(element.id)
            .set(element)
            .await()
    }

    suspend fun updateElementPosition(elementId: String, x: Float, y: Float) {
        if (userId.isBlank()) return
        
        firestore
            .collection("galaxies")
            .document(userId)
            .collection("elements")
            .document(elementId)
            .update(mapOf("positionX" to x, "positionY" to y))
            .await()
    }
}
