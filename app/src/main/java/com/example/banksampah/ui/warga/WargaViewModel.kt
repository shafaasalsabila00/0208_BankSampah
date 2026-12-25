package com.example.banksampah.ui.warga

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banksampah.data.model.Warga
import com.example.banksampah.data.model.WargaRequest
import com.example.banksampah.data.repository.WargaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormWarga(
    val id: Int? = null,
    val nama: String = "",
    val email: String = "",
    val noTelepon: String = "",
    val alamat: String = "",
    val namaError: String? = null,
    val emailError: String? = null
)

data class WargaUiState(
    val daftar: List<Warga> = emptyList(),
    val search: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val pesan: String? = null,
    val form: FormWarga? = null,
    val targetHapus: Warga? = null
)

class WargaViewModel : ViewModel() {

    private val repository = WargaRepository()
    private var muatJob: Job? = null

    private val _uiState = MutableStateFlow(WargaUiState())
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

    fun bukaTambah() = _uiState.update { it.copy(form = FormWarga()) }

    fun bukaUbah(item: Warga) = _uiState.update {
        it.copy(
            form = FormWarga(
                item.id, item.nama, item.email,
                item.noTelepon.orEmpty(), item.alamat.orEmpty()
            )
        )
    }

    fun ubahForm(form: FormWarga) = _uiState.update { it.copy(form = form) }

    fun tutupForm() = _uiState.update { it.copy(form = null) }

    fun simpan() {
        val form = _uiState.value.form ?: return
        if (_uiState.value.isSaving) return

        val namaError = if (form.nama.isBlank()) "Nama wajib diisi." else null
        val emailError =
            if (Patterns.EMAIL_ADDRESS.matcher(form.email.trim()).matches()) null
            else "Format email tidak valid."

        if (namaError != null || emailError != null) {
            ubahForm(form.copy(namaError = namaError, emailError = emailError))
            return
        }

        val request = WargaRequest(
            form.nama.trim(),
            form.email.trim(),
            form.noTelepon.trim().ifBlank { null },
            form.alamat.trim().ifBlank { null }
        )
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

    fun mintaHapus(item: Warga) = _uiState.update { it.copy(targetHapus = item) }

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