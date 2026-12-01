package com.kivi.kivigalaxyapp.data.repository

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaRepository @Inject constructor(
    private val storage: FirebaseStorage
) {
    suspend fun uploadMedia(uri: Uri, folder: String): String? {
        return try {
            val fileName = UUID.randomUUID().toString()
            val ref = storage.reference.child("$folder/$fileName")
            ref.putFile(uri).await()
            ref.downloadUrl.await().toString()
        } catch (e: Exception) {
            null
        }
    }
}
