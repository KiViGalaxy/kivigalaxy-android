package com.kivi.kivigalaxyapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AvatarRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun saveConfig(userId: String, config: AvatarConfig) {
        val docId = if (config.id.isEmpty()) {
            firestore.collection("avatarConfigs").document().id
        } else {
            config.id
        }
        val finalConfig = config.copy(id = docId, userId = userId)
        firestore.collection("avatarConfigs").document(docId).set(finalConfig).await()
        
        // Update user profile with config ID
        firestore.collection("users").document(userId)
            .update("avatarConfigId", docId).await()
    }

    suspend fun getConfig(configId: String): AvatarConfig? {
        return firestore.collection("avatarConfigs").document(configId)
            .get().await().toObject(AvatarConfig::class.java)
    }
}
