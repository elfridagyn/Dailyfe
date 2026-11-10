
package com.example.kostliv.feature.auth.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUiState(
    val userName: String = "",
    val userEmail: String = "",
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String): Boolean {
        if (email.isBlank() || password.isBlank()) {
            setError("Email dan password wajib diisi.")
            return false
        }

        if (!email.contains("@")) {
            setError("Format email tidak valid.")
            return false
        }

        if (password.length < 6) {
            setError("Password minimal 6 karakter.")
            return false
        }

        _uiState.value = _uiState.value.copy(
            userEmail = email,
            userName = email.substringBefore("@"),
            isLoggedIn = true,
            errorMessage = null,
            successMessage = "Login berhasil!"
        )

        return true
    }

    fun register(
        name: String,
        email: String,
        password: String
    ): Boolean {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            setError("Semua kolom wajib diisi.")
            return false
        }

        if (!email.contains("@")) {
            setError("Format email tidak valid.")
            return false
        }

        if (password.length < 6) {
            setError("Password minimal 6 karakter.")
            return false
        }

        _uiState.value = _uiState.value.copy(
            userName = name,
            userEmail = email,
            errorMessage = null,
            successMessage = "Registrasi berhasil! Silakan login."
        )

        return true
    }

    // Validasi email untuk simulasi lupa password Progress 1
    fun sendResetEmail(email: String): Boolean {
        if (email.isBlank()) {
            setError("Email wajib diisi.")
            return false
        }

        if (!email.contains("@") || !email.substringAfter("@").contains(".")) {
            setError("Format email tidak valid.")
            return false
        }

        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = "Instruksi reset password berhasil disiapkan."
        )

        return true
    }

    fun logout() {
        _uiState.value = AuthUiState()
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    private fun setError(message: String) {
        _uiState.value = _uiState.value.copy(
            errorMessage = message,
            successMessage = null
        )
    }
}
