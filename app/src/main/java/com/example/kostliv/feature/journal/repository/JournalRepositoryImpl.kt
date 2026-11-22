package com.example.kostliv.feature.journal.repository

import com.example.kostliv.data.remote.SupabaseClient
import com.example.kostliv.feature.journal.model.JournalEntity
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.toDomain
import com.example.kostliv.feature.journal.model.toInsertPayload
import com.example.kostliv.feature.journal.model.toUpdatePayload
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

/**
 * Implementasi `JournalRepository` yang terhubung langsung ke Supabase Postgrest client.
 */
class JournalRepositoryImpl : JournalRepository {

    private val supabase by lazy { SupabaseClient.client }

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

            val jsonElements = Json.parseToJsonElement(response.data).jsonArray
            val validEntries = mutableListOf<JournalEntry>()
            val invalidDetails = mutableListOf<InvalidRecordDetail>()

            for (element in jsonElements) {
                val recordId = (element as? JsonObject)?.get("id")?.jsonPrimitive?.contentOrNull ?: "unknown"
                try {
                    val entity = Json.decodeFromJsonElement(JournalEntity.serializer(), element)
                    validEntries.add(entity.toDomain())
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

    override suspend fun addJournal(entry: JournalEntry): Result<JournalEntry> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.failure(IllegalStateException("Pengguna belum terautentikasi."))

            val payload = entry.toInsertPayload(userId)

            val insertedEntity = supabase.from("journals")
                .insert(payload) {
                    select()
                }.decodeSingle<JournalEntity>()

            Result.success(insertedEntity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateJournal(updatedEntry: JournalEntry): Result<JournalEntry> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.failure(IllegalStateException("Pengguna belum terautentikasi."))

            val payload = updatedEntry.toUpdatePayload()

            val updatedEntity = supabase.from("journals")
                .update(payload) {
                    filter {
                        eq("id", updatedEntry.id)
                        eq("user_id", userId)
                    }
                    select()
                }.decodeSingle<JournalEntity>()

            Result.success(updatedEntity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteJournal(id: String): Result<Unit> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.failure(IllegalStateException("Pengguna belum terautentikasi."))

            val response = supabase.from("journals").delete {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
                select()
            }

            val deletedList = response.decodeList<JournalEntity>()
            if (deletedList.isEmpty()) {
                Result.failure(NoSuchElementException("Catatan jurnal dengan id '$id' tidak ditemukan atau bukan milik akun ini."))
            } else {
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
