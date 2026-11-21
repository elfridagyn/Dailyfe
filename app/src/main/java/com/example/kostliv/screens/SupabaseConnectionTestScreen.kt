
package com.example.kostliv.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kostliv.data.remote.SupabaseConnectionTest
import kotlinx.coroutines.launch

@Composable
fun SupabaseConnectionTestScreen() {

    val scope = rememberCoroutineScope()

    var isLoading by remember {
        mutableStateOf(false)
    }

    var result by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Dailyfe - Supabase Test",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Uji koneksi aplikasi dengan database Supabase"
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                scope.launch {

                    isLoading = true
                    result = null

                    val response =
                        SupabaseConnectionTest.testConnection()

                    result = response.fold(
                        onSuccess = { it },
                        onFailure = {
                            "Gagal terhubung: ${it.message}"
                        }
                    )

                    isLoading = false
                }
            },
            enabled = !isLoading
        ) {
            Text(
                if (isLoading) {
                    "Menghubungkan..."
                } else {
                    "Tes Koneksi Supabase"
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        result?.let { message ->

            Text(
                text = message,
                color = if (message.startsWith("Berhasil")) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}
