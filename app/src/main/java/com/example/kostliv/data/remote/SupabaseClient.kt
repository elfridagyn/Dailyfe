package com.example.kostliv.data.remote

import com.example.kostliv.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemoryCodeVerifierCache
import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {

    val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
    ) {
        val isUnitTest = try {
            Class.forName("org.junit.Test")
            true
        } catch (_: Throwable) {
            false
        }

        install(Auth) {
            scheme = "dailyfe"
            host = "auth-callback"
            if (isUnitTest) {
                // Hanya digunakan pada environment JVM unit test agar SettingsSessionManager tidak error
                sessionManager = MemorySessionManager()
                codeVerifierCache = MemoryCodeVerifierCache()
            }
        }
        install(Postgrest)
        install(Storage)
    }
}
