package com.example.banksampah.ui.setoran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banksampah.data.local.FotoStorage
import com.example.banksampah.data.model.JenisSampah
import com.example.banksampah.data.model.Setoran
import com.example.banksampah.data.model.SetoranRequest
import com.example.banksampah.data.model.Warga
import com.example.banksampah.data.repository.JenisSampahRepository
import com.example.banksampah.data.repository.SetoranRepository
import com.example.banksampah.data.repository.WargaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class FormSetoran(
    val id: Int? = null,
    val userId: Int? = null,
    val jenisSampahId: Int? = null,
    val berat: String = "",
    val tanggal: String = "",
    val fotoPath: String? = null,
    val fotoLama: String? = null,
    val wargaError: String? = null,
    val jenisError: String? = null,
    val beratError: String? = null,
    val tanggalError: String? = null
)

data class SetoranUiState(
    val daftar: List<Setoran> = emptyList(),
    val daftarWarga: List<Warga> = emptyList(),
    val daftarJenis: List<JenisSampah> = emptyList(),
    val search: String = "",
    val tanggal: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val pesan: String? = null,
    val form: FormSetoran? = null,
    val targetHapus: Setoran? = null
)

class SetoranViewModel : ViewModel() {

    private val repository = SetoranRepository()
    private val wargaRepository = WargaRepository()
    private val jenisRepository = JenisSampahRepository()
    private var muatJob: Job? = null

    private val _uiState = MutableStateFlow(SetoranUiState())
    val uiState = _uiState.asStateFlow()

    fun muat() {
        muatJob?.cancel()
        muatJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAll(_uiState.value.search, _uiState.value.tanggal)
                .onSuccess { data -> _uiState.update { it.copy(isLoading = false, daftar = data) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
        }
    }

    // Isi pilihan warga & jenis sampah. Hanya dipanggil untuk petugas.
    fun muatPilihan() {
        viewModelScope.launch {
            wargaRepository.getAll("")
                .onSuccess { data -> _uiState.update { it.copy(daftarWarga = data) } }
                .onFailure { e -> _uiState.update { it.copy(pesan = e.message) } }
            jenisRepository.getAll("")
                .onSuccess { data -> _uiState.update { it.copy(daftarJenis = data) } }
                .onFailure { e -> _uiState.update { it.copy(pesan = e.message) } }
        }
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(search = value) }
        muat()
    }

    fun onTanggalChange(value: String) {
        _uiState.update { it.copy(tanggal = value) }
        // Cari hanya kalau tanggal kosong atau sudah lengkap (YYYY-MM-DD)
        if (value.isBlank() || value.length == 10) muat()
    }

    fun bukaTambah() {
        _uiState.update { it.copy(form = FormSetoran(tanggal = LocalDate.now().toString())) }
        muatPilihan()
    }

    fun bukaUbah(item: Setoran) {
        _uiState.update {
            it.copy(
                form = FormSetoran(
                    id = item.id,
                    userId = item.userId,
                    jenisSampahId = item.jenisSampahId,
                    berat = item.beratKg,
                    tanggal = item.tanggal,
                    fotoPath = item.fotoBukti,
                    fotoLama = item.fotoBukti
                )
            )
        }
        muatPilihan()
    }

    fun ubahForm(form: FormSetoran) = _uiState.update { it.copy(form = form) }

    fun pasangFoto(path: String) {
        val form = _uiState.value.form
        if (form == null) {
            FotoStorage.hapus(path)
            return
        }
        // Buang foto pilihan sebelumnya yang belum sempat disimpan
        if (form.fotoPath != form.fotoLama) form.fotoPath?.let { FotoStorage.hapus(it) }
        ubahForm(form.copy(fotoPath = path))
    }

    fun tutupForm() {
        if (_uiState.value.isSaving) return
        val form = _uiState.value.form ?: return
        if (form.fotoPath != form.fotoLama) form.fotoPath?.let { FotoStorage.hapus(it) }
        _uiState.update { it.copy(form = null) }
    }

    fun simpan() {
        val form = _uiState.value.form ?: return
        if (_uiState.value.isSaving) return

        val userId = form.userId
        val jenisId = form.jenisSampahId
        val berat = form.berat.trim().replace(',', '.').toDoubleOrNull()
        val tanggalValid = runCatching { LocalDate.parse(form.tanggal) }.isSuccess

        val wargaError = if (userId == null) "Pilih warga." else null
        val jenisError = if (jenisId == null) "Pilih jenis sampah." else null
        val beratError = if (berat == null || berat <= 0) "Isi angka lebih dari 0." else null
        val tanggalError = if (!tanggalValid) "Format tanggal YYYY-MM-DD." else null

        if (userId == null || jenisId == null || berat == null ||
            beratError != null || tanggalError != null
        ) {
            ubahForm(
                form.copy(
                    wargaError = wargaError,
                    jenisError = jenisError,
                    beratError = beratError,
                    tanggalError = tanggalError
                )
            )
            return
        }

        val request = SetoranRequest(userId, jenisId, berat, form.tanggal, form.fotoPath)
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val hasil = if (form.id == null) repository.create(request)
            else repository.update(form.id, request)

            hasil
                .onSuccess { res ->
                    // Foto lama sudah diganti, hapus dari penyimpanan
                    if (form.fotoLama != form.fotoPath) form.fotoLama?.let { FotoStorage.hapus(it) }
                    _uiState.update { it.copy(isSaving = false, form = null, pesan = res.message) }
                    muat()
                }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, pesan = e.message) } }
        }
    }

    fun mintaHapus(item: Setoran) = _uiState.update { it.copy(targetHapus = item) }

    fun batalHapus() = _uiState.update { it.copy(targetHapus = null) }

    fun hapus() {
        val target = _uiState.value.targetHapus ?: return
        batalHapus()
        viewModelScope.launch {
            repository.delete(target.id)
                .onSuccess { res ->
                    target.fotoBukti?.let { FotoStorage.hapus(it) }
                    _uiState.update { it.copy(pesan = res.message) }
                    muat()
                }
                .onFailure { e -> _uiState.update { it.copy(pesan = e.message) } }
        }
    }

    fun pesanSelesai() = _uiState.update { it.copy(pesan = null) }
}