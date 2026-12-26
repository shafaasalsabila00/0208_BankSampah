package com.example.banksampah.ui.setoran

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.banksampah.data.local.FotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SetoranFormDialog(
    form: FormSetoran,
    state: SetoranUiState,
    viewModel: SetoranViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var fotoGagal by remember { mutableStateOf(false) }

    val pilihGaleri = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = withContext(Dispatchers.IO) { FotoStorage.simpan(context, uri) }
                fotoGagal = path == null
                if (path != null) viewModel.pasangFoto(path)
            }
        }
    }

    val tutup = {
        viewModel.pesanSelesai()
        viewModel.tutupForm()
    }

    AlertDialog(
        onDismissRequest = tutup,
        title = { Text(if (form.id == null) "Tambah Setoran" else "Ubah Setoran") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Pilihan(
                    label = "Warga",
                    terpilih = state.daftarWarga.find { it.id == form.userId }?.nama,
                    daftar = state.daftarWarga.map { it.id to it.nama },
                    error = form.wargaError,
                    enabled = form.id == null,
                    onPilih = { viewModel.ubahForm(form.copy(userId = it, wargaError = null)) }
                )
                Pilihan(
                    label = "Jenis sampah",
                    terpilih = state.daftarJenis.find { it.id == form.jenisSampahId }?.nama,
                    daftar = state.daftarJenis.map { it.id to "${it.nama} (${it.poinPerKg} poin/kg)" },
                    error = form.jenisError,
                    onPilih = { viewModel.ubahForm(form.copy(jenisSampahId = it, jenisError = null)) }
                )
                OutlinedTextField(
                    value = form.berat,
                    onValueChange = { viewModel.ubahForm(form.copy(berat = it, beratError = null)) },
                    label = { Text("Berat (kg)") },
                    isError = form.beratError != null,
                    supportingText = { form.beratError?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = form.tanggal,
                    onValueChange = { viewModel.ubahForm(form.copy(tanggal = it, tanggalError = null)) },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    isError = form.tanggalError != null,
                    supportingText = { form.tanggalError?.let { Text(it) } },
                    singleLine = true
                )
                form.fotoPath?.let { FotoPreview(it) }
                OutlinedButton(
                    onClick = { pilihGaleri.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (form.fotoPath == null) "Pilih foto dari galeri" else "Ganti foto")
                }
                if (fotoGagal) {
                    Text("Foto gagal disimpan.", color = MaterialTheme.colorScheme.error)
                }
                state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = viewModel::simpan, enabled = !state.isSaving) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = tutup) { Text("Batal") } }
    )
}

@Composable
private fun Pilihan(
    label: String,
    terpilih: String?,
    daftar: List<Pair<Int, String>>,
    error: String?,
    onPilih: (Int) -> Unit,
    enabled: Boolean = true
) {
    var terbuka by remember { mutableStateOf(false) }

    Column {
        Box {
            OutlinedButton(
                onClick = { terbuka = true },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(terpilih ?: "Pilih $label")
            }
            DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
                daftar.forEach { (id, teks) ->
                    DropdownMenuItem(
                        text = { Text(teks) },
                        onClick = {
                            onPilih(id)
                            terbuka = false
                        }
                    )
                }
            }
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}