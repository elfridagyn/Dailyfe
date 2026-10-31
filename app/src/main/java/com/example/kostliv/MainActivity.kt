
package com.example.kostliv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.kostliv.feature.auth.RegisterScreen
import com.example.kostliv.ui.theme.KostLivTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            KostLivTheme {
                RegisterScreen(
                    onRegisterClick = { name, email, password ->
                        // Sementara belum terhubung ke database
                    },
                    onLoginClick = {
                        // Navigasi ke Login akan dibuat berikutnya
                    }
                )
            }
        }
    }
}
