package com.example.banksampah.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banksampah.data.repository.ProfilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WargaHomeUiState(
    val saldoPoin: Int? = null,
    val errorMessage: String? = null
)

class WargaHomeViewModel : ViewModel() {

    private val repository = ProfilRepository()

    private val _uiState = MutableStateFlow(WargaHomeUiState())
    val uiState = _uiState.asStateFlow()

    fun muatSaldo() {
        _uiState.update { it.copy(errorMessage = null) }
        viewModelScope.launch {
            repository.getProfil()
                .onSuccess { profil -> _uiState.update { it.copy(saldoPoin = profil.saldoPoin) } }
                .onFailure { e -> _uiState.update { it.copy(errorMessage = e.message) } }
        }
    }
}