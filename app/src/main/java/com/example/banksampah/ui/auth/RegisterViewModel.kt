package com.example.banksampah.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banksampah.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val success: Boolean = false
)

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState = _uiState.asStateFlow()

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun register() {
        val s = _uiState.value
        if (s.isLoading) return

        val namaError = if (s.nama.isBlank()) "Nama wajib diisi." else null
        val emailError =
            if (Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches()) null
            else "Format email tidak valid."
        val passwordError = if (s.password.length < 6) "Password minimal 6 karakter." else null

        _uiState.update {
            it.copy(namaError = namaError, emailError = emailError, passwordError = passwordError)
        }
        if (namaError != null || emailError != null || passwordError != null) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            repository.register(s.nama.trim(), s.email.trim(), s.password)
                .onSuccess { _uiState.update { it.copy(isLoading = false, success = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }
}