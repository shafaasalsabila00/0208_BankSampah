package com.example.banksampah.ui.setoran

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
fun SetoranScreen(
    isPetugas: Boolean,
    modifier: Modifier = Modifier,
    viewModel: SetoranViewModel = viewModel()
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
                if (isPetugas) "Kelola Setoran" else "Setoran Saya",
                style = MaterialTheme.typography.headlineMedium
            )

            // Cari nama hanya untuk petugas
            if (isPetugas) {
                OutlinedTextField(
                    value = state.search,
                    onValueChange = viewModel::onSearchChange,
                    label = { Text("Cari nama warga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = state.tanggal,
                onValueChange = viewModel::onTanggalChange,
                label = { Text("Cari tanggal (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (isPetugas) {
                Button(onClick = viewModel::bukaTambah, modifier = Modifier.fillMaxWidth()) {
                    Text("Tambah Setoran")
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
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(item.namaWarga, style = MaterialTheme.typography.titleMedium)
                            Text("${item.namaJenisSampah} • ${item.beratKg} kg")
                            Text("+${item.poinDidapat} poin")
                            Text(item.tanggal, style = MaterialTheme.typography.bodySmall)
                            item.fotoBukti?.let {
                                Spacer(modifier = Modifier.height(8.dp))
                                FotoPreview(it)
                            }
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

        SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter))
    }

    state.form?.let { form ->
        SetoranFormDialog(form = form, state = state, viewModel = viewModel)
    }

    state.targetHapus?.let { item ->
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text("Hapus Setoran") },
            text = { Text("Yakin ingin menghapus setoran ${item.namaWarga} tanggal ${item.tanggal}?") },
            confirmButton = { TextButton(onClick = viewModel::hapus) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = viewModel::batalHapus) { Text("Batal") } }
        )
    }
}