package com.kivi.kivigalaxyapp.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.kivi.kivigalaxyapp.data.model.AvatarConfig
import com.kivi.kivigalaxyapp.data.model.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Singleton
class ProfileRepository @Inject constructor(
    private val db     : FirebaseFirestore,
    private val auth   : FirebaseAuth,
    private val storage: FirebaseStorage
) {
    private val me get() = auth.currentUser?.uid ?: ""

    fun observeOwnProfile(): Flow<UserProfile> = observeProfile(me)

    fun observeProfile(userId: String): Flow<UserProfile> = callbackFlow {
        if (userId.isBlank()) {
            trySend(UserProfile())
            return@callbackFlow
        }
        val l = db.collection("users").document(userId)
            .addSnapshotListener { s, e ->
                if (e != null) { return@addSnapshotListener }
                s?.toObject(UserProfile::class.java)?.let { trySend(it) }
            }
        awaitClose { l.remove() }
    }

    suspend fun updateProfile(updates: Map<String, Any>) {
        if (me.isBlank()) return
        db.collection("users").document(me).update(updates).await()
    }

    suspend fun updateUsername(newUsername: String, oldUsername: String) {
        if (me.isBlank()) return
        val batch = db.batch()
        // Release old username
        if (oldUsername.isNotEmpty() && oldUsername != newUsername) {
            batch.delete(db.collection("usernames").document(oldUsername))
        }
        // Reserve new username
        batch.set(db.collection("usernames").document(newUsername),
            mapOf("uid" to me))
        // Update profile
        batch.update(db.collection("users").document(me),
            "username", newUsername)
        batch.commit().await()
    }

    suspend fun isUsernameAvailable(username: String): Boolean {
        if (username.isBlank()) return false
        val doc = db.collection("usernames").document(username).get().await()
        return !doc.exists() || doc.getString("uid") == me
    }

    suspend fun uploadProfilePhoto(uri: Uri): String {
        if (me.isBlank()) return ""
        val path = "profile_photos/$me/photo_${System.currentTimeMillis()}.jpg"
        val ref  = storage.reference.child(path)
        ref.putFile(uri).await()
        val url = ref.downloadUrl.await().toString()
        // Update profile
        db.collection("users").document(me)
            .update(mapOf("photoUrl" to url, "useAvatar" to false)).await()
        return url
    }

    suspend fun saveAvatarConfig(config: AvatarConfig): String {
        if (me.isBlank()) return ""
        val configRef = db.collection("avatarConfigs").document(config.id)
        configRef.set(config.copy(userId = me)).await()
        db.collection("users").document(me)
            .update(mapOf(
                "avatarConfigId" to config.id,
                "useAvatar" to true
            )).await()
        return config.id
    }

    suspend fun loadAvatarConfig(configId: String): AvatarConfig? {
        if (configId.isBlank()) return null
        return db.collection("avatarConfigs").document(configId)
            .get().await().toObject(AvatarConfig::class.java)
    }

    suspend fun saveTheme(userId: String, theme: Any) {
        // Implementation for theme saving
    }

    suspend fun addEnergy(userId: String, amount: Int) {
        db.collection("users").document(userId).update("energyPoints", FieldValue.increment(amount.toLong())).await()
    }

    fun observeFollowers(userId: String): Flow<List<UserProfile>> = callbackFlow {
        val l = db.collection("users").document(userId)
            .collection("followers")
            .addSnapshotListener { s, _ ->
                val ids = s?.documents?.map { it.id } ?: emptyList()
                CoroutineScope(Dispatchers.IO).launch {
                    val profiles = ids.mapNotNull { id ->
                        db.collection("users").document(id)
                            .get().await().toObject(UserProfile::class.java)
                    }
                    trySend(profiles)
                }
            }
        awaitClose { l.remove() }
    }

    suspend fun removeFollower(followerId: String) {
        if (me.isBlank()) return
        val batch = db.batch()
        batch.delete(db.collection("users").document(me)
            .collection("followers").document(followerId))
        batch.delete(db.collection("users").document(followerId)
            .collection("following").document(me))
        batch.update(db.collection("users").document(me),
            "followerCount", FieldValue.increment(-1))
        batch.update(db.collection("users").document(followerId),
            "followingCount", FieldValue.increment(-1))
        batch.commit().await()
    }

    suspend fun followUser(targetUserId: String) {
        if (me.isBlank() || targetUserId == me) return
        val batch = db.batch()
        
        batch.set(db.collection("users").document(me).collection("following").document(targetUserId), mapOf("timestamp" to System.currentTimeMillis()))
        batch.set(db.collection("users").document(targetUserId).collection("followers").document(me), mapOf("timestamp" to System.currentTimeMillis()))
        
        batch.update(db.collection("users").document(me), "followingCount", FieldValue.increment(1))
        batch.update(db.collection("users").document(targetUserId), "followerCount", FieldValue.increment(1))
        
        batch.commit().await()
    }

    suspend fun unfollowUser(targetUserId: String) {
        if (me.isBlank() || targetUserId == me) return
        val batch = db.batch()
        
        batch.delete(db.collection("users").document(me).collection("following").document(targetUserId))
        batch.delete(db.collection("users").document(targetUserId).collection("followers").document(me))
        
        batch.update(db.collection("users").document(me), "followingCount", FieldValue.increment(-1))
        batch.update(db.collection("users").document(targetUserId), "followerCount", FieldValue.increment(-1))
        
        batch.commit().await()
    }
}
