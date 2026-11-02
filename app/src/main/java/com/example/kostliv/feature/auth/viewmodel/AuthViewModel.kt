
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

    // Login dummy untuk Progress 1
    fun login(email: String, password: String): Boolean {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Email dan password wajib diisi.",
                successMessage = null
            )
            return false
        }

        if (!email.contains("@")) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Format email tidak valid.",
                successMessage = null
            )
            return false
        }

        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Password minimal 6 karakter.",
                successMessage = null
            )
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

    // Register dummy untuk Progress 1
    fun register(
        name: String,
        email: String,
        password: String
    ): Boolean {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Semua kolom wajib diisi.",
                successMessage = null
            )
            return false
        }

        if (!email.contains("@")) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Format email tidak valid.",
                successMessage = null
            )
            return false
        }

        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Password minimal 6 karakter.",
                successMessage = null
            )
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

    fun logout() {
        _uiState.value = AuthUiState()
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}
