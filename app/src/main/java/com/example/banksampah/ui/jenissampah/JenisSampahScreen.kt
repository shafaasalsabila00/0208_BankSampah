package com.example.banksampah.ui.jenissampah

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

@Composable
fun JenisSampahScreen(
    modifier: Modifier = Modifier,
    viewModel: JenisSampahViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.muat() }

    LaunchedEffect(state.pesan, state.form == null) {
        val pesan = state.pesan
        if (pesan != null && state.form == null) {
            snackbar.showSnackbar(pesan)
            viewModel.pesanSelesai()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Jenis Sampah", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                label = { Text("Cari nama") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(onClick = viewModel::bukaTambah, modifier = Modifier.fillMaxWidth()) {
                Text("Tambah Jenis Sampah")
            }

            if (state.isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::muat) { Text("Coba lagi") }
            }

            if (!state.isLoading && state.errorMessage == null && state.daftar.isEmpty()) {
                Text("Data tidak ditemukan.")
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.daftar, key = { it.id }) { item ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("♻️", fontSize = 26.sp)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.nama, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${formatPoin(item.poinPerKg)} poin/kg",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!item.deskripsi.isNullOrBlank()) {
                                    Text(
                                        item.deskripsi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    TextButton(onClick = { viewModel.bukaUbah(item) }) { Text("Ubah") }
                                    TextButton(onClick = { viewModel.mintaHapus(item) }) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter))
    }

    state.form?.let { form ->
        AlertDialog(
            onDismissRequest = { viewModel.pesanSelesai(); viewModel.tutupForm() },
            title = { Text(if (form.id == null) "Tambah Jenis Sampah" else "Ubah Jenis Sampah") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = form.nama,
                        onValueChange = {
                            viewModel.pesanSelesai()
                            viewModel.ubahForm(form.copy(nama = it, namaError = null))
                        },
                        label = { Text("Nama") },
                        isError = form.namaError != null,
                        supportingText = { form.namaError?.let { Text(it) } },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = form.poin,
                        onValueChange = {
                            viewModel.ubahForm(form.copy(poin = it, poinError = null))
                        },
                        label = { Text("Poin per kg") },
                        isError = form.poinError != null,
                        supportingText = { form.poinError?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = form.deskripsi,
                        onValueChange = { viewModel.ubahForm(form.copy(deskripsi = it)) },
                        label = { Text("Deskripsi (opsional)") }
                    )
                    state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::simpan, enabled = !state.isSaving) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.pesanSelesai(); viewModel.tutupForm() }) {
                    Text("Batal")
                }
            }
        )
    }

    state.targetHapus?.let { item ->
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text("Hapus Jenis Sampah") },
            text = { Text("Yakin ingin menghapus ${item.nama}?") },
            confirmButton = { TextButton(onClick = viewModel::hapus) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = viewModel::batalHapus) { Text("Batal") } }
        )
    }
}

private fun formatPoin(angka: Int): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(angka)