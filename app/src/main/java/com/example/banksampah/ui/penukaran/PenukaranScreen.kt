package com.example.banksampah.ui.penukaran

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PenukaranScreen(
    isPetugas: Boolean,
    modifier: Modifier = Modifier,
    viewModel: PenukaranViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.muat()
        if (!isPetugas) viewModel.muatDataWarga()
    }

    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            snackbar.showSnackbar(it)
            viewModel.pesanSelesai()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    if (isPetugas) "Kelola Penukaran" else "Penukaran Poin",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            if (!isPetugas) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Saldo poin kamu")
                            Text(
                                "${state.saldoPoin ?: "-"} poin",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                    }
                }

                item { Text("Tukar Hadiah", style = MaterialTheme.typography.titleLarge) }

                if (state.daftarHadiah.isEmpty()) {
                    item { Text("Belum ada hadiah.") }
                }

                items(state.daftarHadiah, key = { "hadiah-${it.id}" }) { hadiah ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(hadiah.nama, style = MaterialTheme.typography.titleMedium)
                            Text("${hadiah.poinDibutuhkan} poin")
                            Text(if (hadiah.stok > 0) "Stok: ${hadiah.stok}" else "Stok habis")
                            Button(
                                onClick = { viewModel.mintaTukar(hadiah) },
                                enabled = !state.isSaving
                            ) { Text("Tukar") }
                        }
                    }
                }
            }

            item { Text("Riwayat Penukaran", style = MaterialTheme.typography.titleLarge) }

            item {
                OutlinedTextField(
                    value = state.search,
                    onValueChange = viewModel::onSearchChange,
                    label = {
                        Text(if (isPetugas) "Cari nama warga atau hadiah" else "Cari nama hadiah")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (state.isLoading) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            state.errorMessage?.let { error ->
                item {
                    Column {
                        Text(error, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = viewModel::muat) { Text("Coba lagi") }
                    }
                }
            }

            if (!state.isLoading && state.errorMessage == null && state.daftar.isEmpty()) {
                item { Text("Data tidak ditemukan.") }
            }

            items(state.daftar, key = { "tukar-${it.id}" }) { item ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(item.namaHadiah, style = MaterialTheme.typography.titleMedium)
                        if (isPetugas) Text("Warga: ${item.namaWarga}")
                        Text("${item.poinDipakai} poin")
                        Text("Tanggal: ${item.tanggal}")
                        Text("Status: ${item.status}")

                        if (isPetugas) {
                            Row {
                                if (item.status == "pending") {
                                    TextButton(
                                        onClick = { viewModel.mintaUbahStatus(item, "selesai") },
                                        enabled = !state.isSaving
                                    ) { Text("Selesai") }
                                    TextButton(
                                        onClick = { viewModel.mintaUbahStatus(item, "dibatalkan") },
                                        enabled = !state.isSaving
                                    ) { Text("Batalkan") }
                                } else {
                                    TextButton(
                                        onClick = { viewModel.mintaHapus(item) },
                                        enabled = !state.isSaving
                                    ) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter))
    }

    state.targetTukar?.let { hadiah ->
        AlertDialog(
            onDismissRequest = viewModel::batalTukar,
            title = { Text("Tukar Poin") },
            text = { Text("Tukar ${hadiah.poinDibutuhkan} poin dengan ${hadiah.nama}?") },
            confirmButton = { TextButton(onClick = viewModel::tukar) { Text("Tukar") } },
            dismissButton = { TextButton(onClick = viewModel::batalTukar) { Text("Batal") } }
        )
    }

    state.targetStatus?.let { aksi ->
        AlertDialog(
            onDismissRequest = viewModel::batalUbahStatus,
            title = { Text("Ubah Status") },
            text = {
                Text("Ubah status ${aksi.item.namaHadiah} milik ${aksi.item.namaWarga} menjadi ${aksi.statusBaru}?")
            },
            confirmButton = { TextButton(onClick = viewModel::ubahStatus) { Text("Ya") } },
            dismissButton = { TextButton(onClick = viewModel::batalUbahStatus) { Text("Tidak") } }
        )
    }

    state.targetHapus?.let { item ->
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text("Hapus Catatan") },
            text = { Text("Yakin ingin menghapus catatan ${item.namaHadiah} milik ${item.namaWarga}?") },
            confirmButton = { TextButton(onClick = viewModel::hapus) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = viewModel::batalHapus) { Text("Batal") } }
        )
    }
}