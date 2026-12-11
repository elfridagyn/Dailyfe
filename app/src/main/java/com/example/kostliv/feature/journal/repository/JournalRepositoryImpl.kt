package com.example.kostliv.feature.journal.repository

import com.example.kostliv.data.remote.SupabaseClient
import com.example.kostliv.feature.journal.model.JournalEntity
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.toDomain
import com.example.kostliv.feature.journal.model.toInsertPayload
import com.example.kostliv.feature.journal.model.toUpdatePayload
import io.ktor.http.ContentType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import java.util.UUID
import kotlin.time.Duration.Companion.days

/**
 * Implementasi `JournalRepository` yang terhubung langsung ke Supabase Postgrest & Storage client.
 */
class JournalRepositoryImpl : JournalRepository {

    private val supabase by lazy { SupabaseClient.client }
    private val bucketName = "journal-images"
    private val safeJson = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    override fun getCurrentUserId(): String? {
        return supabase.auth.currentUserOrNull()?.id
    }

    override suspend fun getJournals(): Result<JournalFetchResult> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.failure(IllegalStateException("Pengguna belum terautentikasi."))

            val response = supabase.from("journals").select {
                filter {
                    eq("user_id", userId)
                }
                order(column = "journal_date", order = Order.DESCENDING)
                order(column = "created_at", order = Order.DESCENDING)
            }

            val jsonElements = safeJson.parseToJsonElement(response.data).jsonArray
            val validEntries = mutableListOf<JournalEntry>()
            val invalidDetails = mutableListOf<InvalidRecordDetail>()

            for (element in jsonElements) {
                val recordId = (element as? JsonObject)?.get("id")?.jsonPrimitive?.contentOrNull ?: "unknown"
                try {
                    val entity = safeJson.decodeFromJsonElement(JournalEntity.serializer(), element)

                    // Generate signed URL jika photo_path tersedia (bucket private)
                    val signedUrl = try {
                        if (!entity.photoPath.isNullOrBlank() && entity.photoPath != "null") {
                            supabase.storage.from(bucketName).createSignedUrl(
                                path = entity.photoPath,
                                expiresIn = 7.days
                            )
                        } else null
                    } catch (e: Exception) {
                        System.err.println("Peringatan: Gagal membuat signed URL untuk path '${entity.photoPath}': ${e.message}")
                        null
                    }

                    validEntries.add(entity.toDomain(signedUrl))
                } catch (e: Exception) {
                    val errorCategory = when {
                        e.message?.contains("mood", ignoreCase = true) == true -> "INVALID_MOOD"
                        e.message?.contains("timestamp", ignoreCase = true) == true ||
                                e.message?.contains("created_at", ignoreCase = true) == true -> "INVALID_TIMESTAMP"
                        else -> "DECODING_ERROR"
                    }
                    invalidDetails.add(
                        InvalidRecordDetail(
                            id = recordId,
                            exceptionType = e::class.simpleName ?: "Exception",
                            category = errorCategory
                        )
                    )
                }
            }

            Result.success(
                JournalFetchResult(
                    entries = validEntries,
                    invalidRecordCount = invalidDetails.size,
                    invalidRecordDetails = invalidDetails
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addJournal(
        entry: JournalEntry,
        imageBytes: ByteArray?,
        imageFileName: String?,
        imageMimeType: String?
    ): Result<JournalEntry> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.failure(IllegalStateException("Pengguna belum terautentikasi."))

            var uploadedStoragePath: String? = null

            try {
                if (imageBytes != null && imageBytes.isNotEmpty()) {
                    val ext = resolveExtension(imageMimeType, imageFileName)
                    val uniqueFileName = "${UUID.randomUUID()}.$ext"
                    uploadedStoragePath = "$userId/${entry.id}/$uniqueFileName"
                    supabase.storage.from(bucketName).upload(uploadedStoragePath!!, imageBytes) {
                        upsert = false
                        if (!imageMimeType.isNullOrBlank()) {
                            try {
                                contentType = ContentType.parse(imageMimeType)
                            } catch (parseEx: Exception) {
                                System.err.println("Peringatan: Gagal memparse MIME type: ${parseEx.message}")
                            }
                        }
                    }
                }

                val payload = entry.toInsertPayload(userId, uploadedStoragePath)

                val response = supabase.from("journals")
                    .insert(payload) {
                        select()
                    }

                val jsonElements = safeJson.parseToJsonElement(response.data).jsonArray
                val insertedEntity = safeJson.decodeFromJsonElement(JournalEntity.serializer(), jsonElements.first())

                val signedUrl = uploadedStoragePath?.let { path ->
                    try {
                        supabase.storage.from(bucketName).createSignedUrl(path, expiresIn = 7.days)
                    } catch (e: Exception) {
                        System.err.println("Peringatan: Gagal membuat signed URL setelah insert: ${e.message}")
                        null
                    }
                }

                Result.success(insertedEntity.toDomain(signedUrl))
            } catch (innerEx: Exception) {
                // Rollback dengan pelaporan error jika pembersihan file gagal
                uploadedStoragePath?.let { path ->
                    try {
                        supabase.storage.from(bucketName).delete(listOf(path))
                    } catch (cleanupEx: Exception) {
                        System.err.println("Peringatan: Pembersihan file upload (rollback) gagal: ${cleanupEx.message}")
                    }
                }
                throw innerEx
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateJournal(
        updatedEntry: JournalEntry,
        newImageBytes: ByteArray?,
        newImageFileName: String?,
        newImageMimeType: String?,
        removeExistingImage: Boolean
    ): Result<JournalEntry> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.failure(IllegalStateException("Pengguna belum terautentikasi."))

            // Ambil data lama untuk mengetahui photo_path sebelumnya
            val existingResponse = supabase.from("journals").select {
                filter {
                    eq("id", updatedEntry.id)
                    eq("user_id", userId)
                }
            }

            val existingElements = safeJson.parseToJsonElement(existingResponse.data).jsonArray
            val existingEntity = if (existingElements.isNotEmpty()) {
                safeJson.decodeFromJsonElement(JournalEntity.serializer(), existingElements.first())
            } else null

            val oldPhotoPath = existingEntity?.photoPath?.trim()?.takeIf { it.isNotBlank() && it != "null" }
            var newPhotoPath = oldPhotoPath
            var newlyUploadedPath: String? = null

            try {
                if (removeExistingImage) {
                    newPhotoPath = null
                } else if (newImageBytes != null && newImageBytes.isNotEmpty()) {
                    val ext = resolveExtension(newImageMimeType, newImageFileName)
                    val uniqueFileName = "${UUID.randomUUID()}.$ext"
                    newPhotoPath = "$userId/${updatedEntry.id}/$uniqueFileName"
                    newlyUploadedPath = newPhotoPath
                    supabase.storage.from(bucketName).upload(newPhotoPath!!, newImageBytes) {
                        upsert = false
                        if (!newImageMimeType.isNullOrBlank()) {
                            try {
                                contentType = ContentType.parse(newImageMimeType)
                            } catch (parseEx: Exception) {
                                System.err.println("Peringatan: Gagal memparse MIME type: ${parseEx.message}")
                            }
                        }
                    }
                }

                val payload = updatedEntry.toUpdatePayload(newPhotoPath)

                // 1. UPDATE database terlebih dahulu
                val updateResponse = supabase.from("journals")
                    .update(payload) {
                        filter {
                            eq("id", updatedEntry.id)
                            eq("user_id", userId)
                        }
                        select()
                    }

                val updatedElements = safeJson.parseToJsonElement(updateResponse.data).jsonArray
                val updatedEntity = safeJson.decodeFromJsonElement(JournalEntity.serializer(), updatedElements.first())

                // 2. Hapus gambar lama HANYA SETELAH update database berhasil
                if ((newlyUploadedPath != null && !oldPhotoPath.isNullOrBlank() && oldPhotoPath != newlyUploadedPath) ||
                    (removeExistingImage && !oldPhotoPath.isNullOrBlank())
                ) {
                    try {
                        supabase.storage.from(bucketName).delete(listOf(oldPhotoPath!!))
                    } catch (oldDeleteEx: Exception) {
                        System.err.println("Peringatan: Gagal membersihkan gambar lama di storage: ${oldDeleteEx.message}")
                    }
                }

                val signedUrl = updatedEntity.photoPath?.takeIf { it.isNotBlank() && it != "null" }?.let { path ->
                    try {
                        supabase.storage.from(bucketName).createSignedUrl(path, expiresIn = 7.days)
                    } catch (e: Exception) {
                        System.err.println("Peringatan: Gagal membuat signed URL setelah update: ${e.message}")
                        null
                    }
                }

                Result.success(updatedEntity.toDomain(signedUrl))
            } catch (innerEx: Exception) {
                // Rollback HANYA file baru jika UPDATE database gagal (gambar lama dijamin aman)
                newlyUploadedPath?.let { path ->
                    try {
                        supabase.storage.from(bucketName).delete(listOf(path))
                    } catch (cleanupEx: Exception) {
                        System.err.println("Peringatan: Gagal membersihkan file baru saat rollback update: ${cleanupEx.message}")
                    }
                }
                Result.failure(innerEx)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteJournal(id: String): Result<Unit> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.failure(IllegalStateException("Pengguna belum terautentikasi."))

            // 1. Verifikasi keberadaan record di database terlebih dahulu
            val existingResponse = supabase.from("journals").select {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }

            val existingElements = safeJson.parseToJsonElement(existingResponse.data).jsonArray
            if (existingElements.isEmpty()) {
                return Result.failure(NoSuchElementException("Catatan jurnal dengan id '$id' tidak ditemukan atau bukan milik akun ini."))
            }

            val existingEntity = safeJson.decodeFromJsonElement(JournalEntity.serializer(), existingElements.first())
            val photoPath = existingEntity.photoPath?.trim()?.takeIf { it.isNotBlank() && it != "null" }
            var backupBytes: ByteArray? = null

            // 2. Jika jurnal memiliki photoPath, unduh backup foto terlebih dahulu
            if (!photoPath.isNullOrBlank()) {
                try {
                    backupBytes = supabase.storage.from(bucketName).downloadAuthenticated(photoPath)
                } catch (downloadEx: Exception) {
                    val msg = downloadEx.message?.lowercase().orEmpty()
                    val isNotFound = msg.contains("404") ||
                            msg.contains("not found") ||
                            msg.contains("not_found") ||
                            msg.contains("does not exist") ||
                            downloadEx::class.simpleName?.contains("NotFound", ignoreCase = true) == true

                    if (!isNotFound) {
                        return Result.failure(IllegalStateException("Gagal mendownload backup gambar dari Storage sebelum penghapusan: ${downloadEx.message}", downloadEx))
                    } else {
                        System.err.println("Peringatan: File gambar di storage '$photoPath' sudah tidak ditemukan (404), melanjutkan penghapusan database.")
                    }
                }

                if (backupBytes != null && backupBytes.isNotEmpty()) {
                    // 3. Hapus foto dari Storage
                    try {
                        supabase.storage.from(bucketName).delete(listOf(photoPath))
                    } catch (storageEx: Exception) {
                        val msg = storageEx.message?.lowercase().orEmpty()
                        val isNotFound = msg.contains("404") || msg.contains("not found")
                        if (!isNotFound) {
                            return Result.failure(IllegalStateException("Gagal menghapus file gambar dari Storage: ${storageEx.message}", storageEx))
                        }
                    }
                }
            }

            // 4. Lanjutkan penghapusan database dengan select() untuk memverifikasi baris terhapus
            try {
                val deleteResponse = supabase.from("journals").delete {
                    filter {
                        eq("id", id)
                        eq("user_id", userId)
                    }
                    select()
                }

                val deletedElements = safeJson.parseToJsonElement(deleteResponse.data).jsonArray
                if (deletedElements.isEmpty()) {
                    // Jika tidak ada baris yang terhapus, pulihkan gambar ke Storage dari backup jika ada
                    if (!photoPath.isNullOrBlank() && backupBytes != null && backupBytes.isNotEmpty()) {
                        try {
                            supabase.storage.from(bucketName).upload(photoPath, backupBytes) {
                                upsert = true
                            }
                        } catch (restoreEx: Exception) {
                            return Result.failure(IllegalStateException("KRITIS: Hapus DB gagal (0 baris terhapus) dan pemulihan file Storage ke path '$photoPath' juga gagal: ${restoreEx.message}"))
                        }
                    }
                    return Result.failure(NoSuchElementException("Catatan jurnal dengan id '$id' tidak ditemukan atau gagal dihapus dari database."))
                }

                Result.success(Unit)
            } catch (dbEx: Exception) {
                // 5. Jika hapus database throw exception, pulihkan gambar ke Storage dari backup
                if (!photoPath.isNullOrBlank() && backupBytes != null && backupBytes.isNotEmpty()) {
                    try {
                        supabase.storage.from(bucketName).upload(photoPath, backupBytes) {
                            upsert = true
                        }
                    } catch (restoreEx: Exception) {
                        return Result.failure(IllegalStateException("KRITIS: Hapus DB gagal (${dbEx.message}) dan pemulihan file Storage ke path '$photoPath' juga gagal: ${restoreEx.message}"))
                    }
                }
                Result.failure(dbEx)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun resolveExtension(mimeType: String?, fileName: String?): String {
        return when {
            mimeType?.contains("png", ignoreCase = true) == true -> "png"
            mimeType?.contains("webp", ignoreCase = true) == true -> "webp"
            mimeType?.contains("jpeg", ignoreCase = true) == true || mimeType?.contains("jpg", ignoreCase = true) == true -> "jpg"
            mimeType?.contains("gif", ignoreCase = true) == true -> "gif"
            else -> fileName?.substringAfterLast('.', "jpg")?.lowercase()?.takeIf { it.isNotBlank() } ?: "jpg"
        }
    }
}
