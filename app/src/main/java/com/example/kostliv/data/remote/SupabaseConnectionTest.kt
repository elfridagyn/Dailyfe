
package com.example.kostliv.data.remote

import io.github.jan.supabase.postgrest.from

object SupabaseConnectionTest {

    suspend fun testConnection(): Result<String> {
        return try {
            val response = SupabaseClient.client
                .from("connection_test")
                .select()

            Result.success(
                "Berhasil terhubung ke Supabase!"
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
