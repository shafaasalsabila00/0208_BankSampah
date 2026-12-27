package com.example.banksampah.ui.hadiah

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
fun HadiahScreen(
    isPetugas: Boolean,
    modifier: Modifier = Modifier,
    viewModel: HadiahViewModel = viewModel()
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
            Text(
                if (isPetugas) "Kelola Hadiah" else "Katalog Hadiah",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                label = { Text("Cari nama") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (isPetugas) {
                Button(onClick = viewModel::bukaTambah, modifier = Modifier.fillMaxWidth()) {
                    Text("Tambah Hadiah")
                }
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
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🎁", fontSize = 28.sp)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.nama, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${formatPoin(item.poinDibutuhkan)} poin",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (item.stok > 0) "Stok: ${item.stok}" else "Stok habis",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (item.stok > 0) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.error
                                )
                                if (isPetugas) {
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
        }

        SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter))
    }

    state.form?.let { form ->
        val tutup = {
            viewModel.pesanSelesai()
            viewModel.tutupForm()
        }
        val angka = KeyboardOptions(keyboardType = KeyboardType.Number)

        AlertDialog(
            onDismissRequest = tutup,
            title = { Text(if (form.id == null) "Tambah Hadiah" else "Ubah Hadiah") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = form.nama,
                        onValueChange = { viewModel.ubahForm(form.copy(nama = it, namaError = null)) },
                        label = { Text("Nama hadiah") },
                        isError = form.namaError != null,
                        supportingText = { form.namaError?.let { Text(it) } },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = form.poin,
                        onValueChange = { viewModel.ubahForm(form.copy(poin = it, poinError = null)) },
                        label = { Text("Poin dibutuhkan") },
                        isError = form.poinError != null,
                        supportingText = { form.poinError?.let { Text(it) } },
                        keyboardOptions = angka,
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = form.stok,
                        onValueChange = { viewModel.ubahForm(form.copy(stok = it, stokError = null)) },
                        label = { Text("Stok") },
                        isError = form.stokError != null,
                        supportingText = { form.stokError?.let { Text(it) } },
                        keyboardOptions = angka,
                        singleLine = true
                    )
                    state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::simpan, enabled = !state.isSaving) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = tutup) { Text("Batal") } }
        )
    }

    state.targetHapus?.let { item ->
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text("Hapus Hadiah") },
            text = { Text("Yakin ingin menghapus ${item.nama}?") },
            confirmButton = { TextButton(onClick = viewModel::hapus) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = viewModel::batalHapus) { Text("Batal") } }
        )
    }
}

private fun formatPoin(angka: Int): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(angka)