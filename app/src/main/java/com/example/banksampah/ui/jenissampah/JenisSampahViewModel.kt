package com.example.banksampah.ui.jenissampah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banksampah.data.model.JenisSampah
import com.example.banksampah.data.model.JenisSampahRequest
import com.example.banksampah.data.repository.JenisSampahRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormJenisSampah(
    val id: Int? = null,
    val nama: String = "",
    val poin: String = "",
    val deskripsi: String = "",
    val namaError: String? = null,
    val poinError: String? = null
)

data class JenisSampahUiState(
    val daftar: List<JenisSampah> = emptyList(),
    val search: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val pesan: String? = null,
    val form: FormJenisSampah? = null,
    val targetHapus: JenisSampah? = null
)

class JenisSampahViewModel : ViewModel() {

    private val repository = JenisSampahRepository()
    private var muatJob: Job? = null

    private val _uiState = MutableStateFlow(JenisSampahUiState())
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

    fun bukaTambah() = _uiState.update { it.copy(form = FormJenisSampah()) }

    fun bukaUbah(item: JenisSampah) = _uiState.update {
        it.copy(
            form = FormJenisSampah(item.id, item.nama, item.poinPerKg.toString(), item.deskripsi.orEmpty())
        )
    }

    fun ubahForm(form: FormJenisSampah) = _uiState.update { it.copy(form = form) }

    fun tutupForm() = _uiState.update { it.copy(form = null) }

    fun simpan() {
        val form = _uiState.value.form ?: return
        if (_uiState.value.isSaving) return

        val poin = form.poin.toIntOrNull()
        val namaError = if (form.nama.isBlank()) "Nama wajib diisi." else null
        val poinError = if (poin == null || poin <= 0) "Isi angka bulat lebih dari 0." else null

        if (namaError != null || poinError != null || poin == null) {
            ubahForm(form.copy(namaError = namaError, poinError = poinError))
            return
        }

        val request = JenisSampahRequest(form.nama.trim(), poin, form.deskripsi.trim().ifBlank { null })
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

    fun mintaHapus(item: JenisSampah) = _uiState.update { it.copy(targetHapus = item) }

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