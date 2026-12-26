package com.example.banksampah.ui.penukaran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banksampah.data.model.Hadiah
import com.example.banksampah.data.model.Penukaran
import com.example.banksampah.data.repository.HadiahRepository
import com.example.banksampah.data.repository.PenukaranRepository
import com.example.banksampah.data.repository.ProfilRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AksiStatus(
    val item: Penukaran,
    val statusBaru: String
)

data class PenukaranUiState(
    val daftar: List<Penukaran> = emptyList(),
    val daftarHadiah: List<Hadiah> = emptyList(),
    val saldoPoin: Int? = null,
    val search: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val pesan: String? = null,
    val targetTukar: Hadiah? = null,
    val targetStatus: AksiStatus? = null,
    val targetHapus: Penukaran? = null
)

class PenukaranViewModel : ViewModel() {

    private val repository = PenukaranRepository()
    private val hadiahRepository = HadiahRepository()
    private val profilRepository = ProfilRepository()
    private var muatJob: Job? = null

    private val _uiState = MutableStateFlow(PenukaranUiState())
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

    // Saldo dan pilihan hadiah. Hanya dipanggil untuk warga.
    fun muatDataWarga() {
        viewModelScope.launch {
            profilRepository.getProfil()
                .onSuccess { profil -> _uiState.update { it.copy(saldoPoin = profil.saldoPoin) } }
                .onFailure { e -> _uiState.update { it.copy(pesan = e.message) } }
            hadiahRepository.getAll("")
                .onSuccess { data -> _uiState.update { it.copy(daftarHadiah = data) } }
                .onFailure { e -> _uiState.update { it.copy(pesan = e.message) } }
        }
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(search = value) }
        muat()
    }

    fun mintaTukar(hadiah: Hadiah) = _uiState.update { it.copy(targetTukar = hadiah) }

    fun batalTukar() = _uiState.update { it.copy(targetTukar = null) }

    fun tukar() {
        val target = _uiState.value.targetTukar ?: return
        batalTukar()
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            repository.create(target.id)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(isSaving = false, saldoPoin = res.data.saldoPoin, pesan = res.message)
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, pesan = e.message) } }
            // Stok dan riwayat bisa berubah, jadi muat ulang
            muatDataWarga()
            muat()
        }
    }

    fun mintaUbahStatus(item: Penukaran, statusBaru: String) =
        _uiState.update { it.copy(targetStatus = AksiStatus(item, statusBaru)) }

    fun batalUbahStatus() = _uiState.update { it.copy(targetStatus = null) }

    fun ubahStatus() {
        val aksi = _uiState.value.targetStatus ?: return
        batalUbahStatus()
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            repository.updateStatus(aksi.item.id, aksi.statusBaru)
                .onSuccess { res -> _uiState.update { it.copy(isSaving = false, pesan = res.message) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, pesan = e.message) } }
            muat()
        }
    }

    fun mintaHapus(item: Penukaran) = _uiState.update { it.copy(targetHapus = item) }

    fun batalHapus() = _uiState.update { it.copy(targetHapus = null) }

    fun hapus() {
        val target = _uiState.value.targetHapus ?: return
        batalHapus()
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            repository.delete(target.id)
                .onSuccess { res -> _uiState.update { it.copy(isSaving = false, pesan = res.message) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, pesan = e.message) } }
            muat()
        }
    }

    fun pesanSelesai() = _uiState.update { it.copy(pesan = null) }
}