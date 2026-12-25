package com.example.banksampah.ui.warga

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun DataWargaScreen(
    modifier: Modifier = Modifier,
    viewModel: WargaViewModel = viewModel()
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
            Text("Data Warga", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                label = { Text("Cari nama") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(onClick = viewModel::bukaTambah, modifier = Modifier.fillMaxWidth()) {
                Text("Tambah Warga")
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
                            Text(item.nama, style = MaterialTheme.typography.titleMedium)
                            Text(item.email)
                            item.noTelepon?.let { Text(it) }
                            item.alamat?.let { Text(it) }
                            Text("Saldo: ${item.saldoPoin} poin")
                            Row {
                                TextButton(onClick = { viewModel.bukaUbah(item) }) { Text("Ubah") }
                                TextButton(onClick = { viewModel.mintaHapus(item) }) { Text("Hapus") }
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

        AlertDialog(
            onDismissRequest = tutup,
            title = { Text(if (form.id == null) "Tambah Warga" else "Ubah Warga") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = form.nama,
                        onValueChange = { viewModel.ubahForm(form.copy(nama = it, namaError = null)) },
                        label = { Text("Nama") },
                        isError = form.namaError != null,
                        supportingText = { form.namaError?.let { Text(it) } },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = form.email,
                        onValueChange = { viewModel.ubahForm(form.copy(email = it, emailError = null)) },
                        label = { Text("Email") },
                        isError = form.emailError != null,
                        supportingText = { form.emailError?.let { Text(it) } },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = form.noTelepon,
                        onValueChange = { viewModel.ubahForm(form.copy(noTelepon = it)) },
                        label = { Text("No. telepon") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = form.alamat,
                        onValueChange = { viewModel.ubahForm(form.copy(alamat = it)) },
                        label = { Text("Alamat") }
                    )
                    if (form.id == null) Text("Password awal: Warga123!")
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
            title = { Text("Hapus Warga") },
            text = { Text("Yakin ingin menghapus ${item.nama}?") },
            confirmButton = { TextButton(onClick = viewModel::hapus) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = viewModel::batalHapus) { Text("Batal") } }
        )
    }
}