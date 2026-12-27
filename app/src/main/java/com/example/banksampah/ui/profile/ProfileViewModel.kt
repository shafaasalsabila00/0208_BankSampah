package com.example.banksampah.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.banksampah.data.local.SessionManager
import com.example.banksampah.data.model.Profil
import com.example.banksampah.data.repository.AuthRepository
import com.example.banksampah.data.repository.ProfilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val nama: String = "",
    val role: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loggedOut: Boolean = false,
    val profil: Profil? = null,
    val isLoadingProfil: Boolean = false,
    val errorProfil: String? = null
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository()
    private val profilRepository = ProfilRepository()
    private val session = SessionManager(application)

    private val _uiState = MutableStateFlow(
        ProfileUiState(nama = session.nama.orEmpty(), role = session.role.orEmpty())
    )
    val uiState = _uiState.asStateFlow()

    fun muatProfil() {
        _uiState.update { it.copy(isLoadingProfil = true, errorProfil = null) }
        viewModelScope.launch {
            profilRepository.getProfil()
                .onSuccess { data ->
                    _uiState.update { it.copy(isLoadingProfil = false, profil = data) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoadingProfil = false, errorProfil = e.message) }
                }
        }
    }

    fun logout() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val token = session.refreshToken
            val error = if (token == null) null else repository.logout(token).exceptionOrNull()

            if (error == null) {
                session.hapusSesi()
                _uiState.update { it.copy(isLoading = false, loggedOut = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
        }
    }
}