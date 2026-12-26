package com.example.banksampah.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banksampah.data.model.Setoran
import com.example.banksampah.data.repository.ProfilRepository
import com.example.banksampah.data.repository.SetoranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WargaHomeUiState(
    val saldoPoin: Int? = null,
    val errorMessage: String? = null,
    val setoranTerbaru: List<Setoran> = emptyList(),
    val isLoadingSetoran: Boolean = false,
    val errorSetoran: String? = null
)

class WargaHomeViewModel : ViewModel() {

    private val repository = ProfilRepository()
    private val setoranRepository = SetoranRepository()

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

    fun muatSetoran() {
        _uiState.update { it.copy(isLoadingSetoran = true, errorSetoran = null) }
        viewModelScope.launch {
            setoranRepository.getAll(search = "", tanggal = "")
                .onSuccess { data ->
                    _uiState.update {
                        it.copy(isLoadingSetoran = false, setoranTerbaru = data.take(3))
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoadingSetoran = false, errorSetoran = e.message)
                    }
                }
        }
    }
}