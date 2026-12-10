package com.techvehicle.app.data.network

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

object NetworkStorageUploader {
    private const val MAX_IMAGE_BYTES = 5L * 1024L * 1024L
    private val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")

    suspend fun uploadProfilePhoto(
        context: Context,
        uid: String,
        imageUri: Uri
    ): Result<String> {
        val path = "professionals/$uid/profile/avatar_${System.currentTimeMillis()}.jpg"
        return uploadValidatedImage(context, imageUri, path)
    }

    suspend fun uploadSupportPhoto(
        context: Context,
        uid: String,
        requestId: String,
        index: Int,
        imageUri: Uri
    ): Result<String> {
        val path = "support_requests/$uid/$requestId/photo_${index}_${System.currentTimeMillis()}.jpg"
        return uploadValidatedImage(context, imageUri, path)
    }

    private suspend fun uploadValidatedImage(
        context: Context,
        imageUri: Uri,
        storagePath: String
    ): Result<String> {
        return try {
            val resolver = context.applicationContext.contentResolver
            val mime = resolver.getType(imageUri)?.lowercase() ?: "image/jpeg"
            if (mime !in ALLOWED_MIME_TYPES) {
                return Result.failure(
                    IllegalArgumentException("Unsupported image format ($mime). Use JPG, PNG, or WebP.")
                )
            }

            val sizeBytes = resolver.query(imageUri, arrayOf(OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (idx >= 0) cursor.getLong(idx) else -1L
                    } else -1L
                } ?: -1L

            if (sizeBytes > MAX_IMAGE_BYTES) {
                return Result.failure(
                    IllegalArgumentException("Selected image exceeds the 5 MB upload limit.")
                )
            }

            val storage = FirebaseStorage.getInstance()
            val ref = storage.reference.child(storagePath)
            val metadata = StorageMetadata.Builder()
                .setContentType(mime)
                .build()

            ref.putFile(imageUri, metadata).await()
            val url = ref.downloadUrl.await().toString()
            Result.success(url)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.localizedMessage.orEmpty()
            val friendly = if (msg.contains("Object does not exist", ignoreCase = true) ||
                msg.contains("not found", ignoreCase = true) ||
                msg.contains("403", ignoreCase = true) ||
                msg.contains("Permission", ignoreCase = true)
            ) {
                "Cloud image upload requires Firebase Storage rules deployed & Storage enabled in Firebase Console."
            } else {
                msg.ifBlank { "Image upload failed. Please check your connection." }
            }
            Result.failure(IllegalStateException(friendly, e))
        }
    }
}
