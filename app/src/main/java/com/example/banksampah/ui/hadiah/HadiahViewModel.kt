package com.example.banksampah.ui.hadiah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banksampah.data.model.Hadiah
import com.example.banksampah.data.model.HadiahRequest
import com.example.banksampah.data.repository.HadiahRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormHadiah(
    val id: Int? = null,
    val nama: String = "",
    val poin: String = "",
    val stok: String = "",
    val namaError: String? = null,
    val poinError: String? = null,
    val stokError: String? = null
)

data class HadiahUiState(
    val daftar: List<Hadiah> = emptyList(),
    val search: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val pesan: String? = null,
    val form: FormHadiah? = null,
    val targetHapus: Hadiah? = null
)

class HadiahViewModel : ViewModel() {

    private val repository = HadiahRepository()
    private var muatJob: Job? = null

    private val _uiState = MutableStateFlow(HadiahUiState())
    val uiState = _uiState.asStateFlow()

    fun muat() {
        muatJob?.cancel()
        muatJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAll(_uiState.value.search)
                .onSuccess { data -> _uiState.update { it.copy(isLoading = false, daftar = data) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
        }
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(search = value) }
        muat()
    }

    fun bukaTambah() = _uiState.update { it.copy(form = FormHadiah()) }

    fun bukaUbah(item: Hadiah) = _uiState.update {
        it.copy(
            form = FormHadiah(item.id, item.nama, item.poinDibutuhkan.toString(), item.stok.toString())
        )
    }

    fun ubahForm(form: FormHadiah) = _uiState.update { it.copy(form = form) }

    fun tutupForm() = _uiState.update { it.copy(form = null) }

    fun simpan() {
        val form = _uiState.value.form ?: return
        if (_uiState.value.isSaving) return

        val poin = form.poin.toIntOrNull()
        val stok = form.stok.toIntOrNull()
        val namaError = if (form.nama.isBlank()) "Nama wajib diisi." else null
        val poinError = if (poin == null || poin <= 0) "Isi angka bulat lebih dari 0." else null
        val stokError = if (stok == null || stok < 0) "Isi angka bulat 0 atau lebih." else null

        if (namaError != null || poinError != null || stokError != null || poin == null || stok == null) {
            ubahForm(form.copy(namaError = namaError, poinError = poinError, stokError = stokError))
            return
        }

        val request = HadiahRequest(form.nama.trim(), poin, stok)
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val hasil = if (form.id == null) repository.create(request)
            else repository.update(form.id, request)

            hasil
                .onSuccess { res ->
                    _uiState.update { it.copy(isSaving = false, form = null, pesan = res.message) }
                    muat()
                }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, pesan = e.message) } }
        }
    }

    fun mintaHapus(item: Hadiah) = _uiState.update { it.copy(targetHapus = item) }

    fun batalHapus() = _uiState.update { it.copy(targetHapus = null) }

    fun hapus() {
        val target = _uiState.value.targetHapus ?: return
        batalHapus()
        viewModelScope.launch {
            repository.delete(target.id)
                .onSuccess { res ->
                    _uiState.update { it.copy(pesan = res.message) }
                    muat()
                }
                .onFailure { e -> _uiState.update { it.copy(pesan = e.message) } }
        }
    }

    fun pesanSelesai() = _uiState.update { it.copy(pesan = null) }
}