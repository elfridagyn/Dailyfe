
package com.example.kostliv.feature.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kostliv.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

data class AuthUiState(
    val userName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val registrationCompleted: Boolean = false,
    val resetEmailSent: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val logoutCompleted: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val supabase = SupabaseClient.client

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // LOGIN
    fun login(email: String, password: String) {

        val cleanEmail = email.trim()

        if (cleanEmail.isBlank() || password.isBlank()) {
            setError("Email dan password wajib diisi.")
            return
        }

        if (!cleanEmail.contains("@")) {
            setError("Format email tidak valid.")
            return
        }

        if (password.length < 6) {
            setError("Password minimal 6 karakter.")
            return
        }

        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            try {

                supabase.auth.signInWith(Email) {
                    this.email = cleanEmail
                    this.password = password
                }

                val user = supabase.auth.currentUserOrNull()
                val fullName = user?.userMetadata?.get("full_name")?.let {
                    if (it is kotlinx.serialization.json.JsonPrimitive) it.content else it.toString().removeSurrounding("\"")
                } ?: cleanEmail.substringBefore("@")

                _uiState.value = _uiState.value.copy(
                    userEmail = cleanEmail,
                    userName = fullName,
                    isLoggedIn = true,
                    isLoading = false,
                    errorMessage = null,
                    successMessage = "Login berhasil!"
                )

            } catch (e: Exception) {

                setError(
                    e.message ?: "Login gagal. Periksa email dan password."
                )
            }
        }
    }

    // REGISTER
    fun register(
        name: String,
        email: String,
        password: String
    ) {

        val cleanName = name.trim()
        val cleanEmail = email.trim()

        if (
            cleanName.isBlank() ||
            cleanEmail.isBlank() ||
            password.isBlank()
        ) {
            setError("Semua kolom wajib diisi.")
            return
        }

        if (!cleanEmail.contains("@")) {
            setError("Format email tidak valid.")
            return
        }

        if (password.length < 6) {
            setError("Password minimal 6 karakter.")
            return
        }

        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null,
                registrationCompleted = false
            )

            try {


                supabase.auth.signUpWith(
                    Email,
                    redirectUrl = "dailyfe://auth-callback"
                ) {
                    this.email = cleanEmail
                    this.password = password

                    data = buildJsonObject {
                        put("full_name", cleanName)
                    }
                }


                _uiState.value = _uiState.value.copy(
                    userName = cleanName,
                    userEmail = cleanEmail,
                    isLoading = false,
                    registrationCompleted = true,
                    successMessage =
                        "Registrasi berhasil! Silakan periksa email untuk verifikasi."
                )

            } catch (e: Exception) {

                setError(
                    e.message ?: "Registrasi gagal. Silakan coba lagi."
                )
            }
        }
    }

    // FORGOT PASSWORD
    fun sendResetEmail(email: String) {

        val cleanEmail = email.trim()

        if (cleanEmail.isBlank()) {
            setError("Email wajib diisi.")
            return
        }

        if (
            !cleanEmail.contains("@") ||
            !cleanEmail.substringAfter("@").contains(".")
        ) {
            setError("Format email tidak valid.")
            return
        }

        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null,
                resetEmailSent = false
            )

            try {

                supabase.auth.resetPasswordForEmail(
                    email = cleanEmail
                )

                _uiState.value = _uiState.value.copy(
                    userEmail = email.trim(),
                    isLoading = false,
                    resetEmailSent = true,
                    successMessage = "Instruksi reset password berhasil dikirim ke email."
                )

            } catch (e: Exception) {

                setError(
                    e.message ?: "Gagal mengirim email reset password."
                )
            }
        }
    }

    // LOGOUT
    fun logout() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                supabase.auth.signOut()

                _uiState.value = AuthUiState(
                    logoutCompleted = true
                )

            } catch (e: Exception) {
                setError(
                    e.message ?: "Gagal logout."
                )
            }
        }
    }

    // UPDATE PROFILE
    fun updateProfile(name: String, onResult: (Boolean, String?) -> Unit) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            onResult(false, "Nama tidak boleh kosong.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                supabase.auth.updateUser {
                    data = buildJsonObject {
                        put("full_name", cleanName)
                    }
                }
                _uiState.value = _uiState.value.copy(
                    userName = cleanName,
                    isLoading = false,
                    successMessage = "Profil berhasil diperbarui."
                )
                onResult(true, null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                onResult(false, e.message)
            }
        }
    }

    // RESET STATUS NAVIGASI
    fun consumeRegistrationCompleted() {

        _uiState.value = _uiState.value.copy(
            registrationCompleted = false
        )
    }

    fun consumeResetEmailSent() {

        _uiState.value = _uiState.value.copy(
            resetEmailSent = false
        )
    }

    fun consumeLogoutCompleted() {

        _uiState.value = _uiState.value.copy(
            logoutCompleted = false
        )
    }

    // MEMBERSIHKAN PESAN
    fun clearMessage() {

        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    // MENANGANI ERROR
    private fun setError(message: String) {

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            errorMessage = message,
            successMessage = null
        )
    }
}
