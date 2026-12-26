package com.example.banksampah.ui.penukaran

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.banksampah.data.model.Hadiah
import com.example.banksampah.data.model.Penukaran

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenukaranScreen(
    isPetugas: Boolean,
    modifier: Modifier = Modifier,
    viewModel: PenukaranViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableIntStateOf(0) }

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
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (isPetugas) "Kelola Penukaran" else "Penukaran Poin",
                style = MaterialTheme.typography.headlineMedium
            )

            if (!isPetugas) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Saldo poin kamu", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "${state.saldoPoin ?: "-"} poin",
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }
                }

                PrimaryTabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Tukar Hadiah") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Riwayat") })
                }
            }

            if (!isPetugas && tab == 0) {
                if (state.daftarHadiah.isEmpty()) Text("Belum ada hadiah.")

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.daftarHadiah, key = { it.id }) { hadiah ->
                        KartuHadiah(
                            hadiah = hadiah,
                            aktif = !state.isSaving,
                            onTukar = { viewModel.mintaTukar(hadiah) }
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = state.search,
                    onValueChange = viewModel::onSearchChange,
                    label = {
                        Text(if (isPetugas) "Cari nama warga atau hadiah" else "Cari nama hadiah")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

                state.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = viewModel::muat) { Text("Coba lagi") }
                }

                if (!state.isLoading && state.errorMessage == null && state.daftar.isEmpty()) {
                    Text("Data tidak ditemukan.")
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.daftar, key = { it.id }) { item ->
                        KartuPenukaran(
                            item = item,
                            isPetugas = isPetugas,
                            aktif = !state.isSaving,
                            onSelesai = { viewModel.mintaUbahStatus(item, "selesai") },
                            onBatalkan = { viewModel.mintaUbahStatus(item, "dibatalkan") },
                            onHapus = { viewModel.mintaHapus(item) }
                        )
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

@Composable
private fun KartuHadiah(hadiah: Hadiah, aktif: Boolean, onTukar: () -> Unit) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(hadiah.nama, style = MaterialTheme.typography.titleMedium)
                Text("${hadiah.poinDibutuhkan} poin", color = MaterialTheme.colorScheme.primary)
                Text(
                    if (hadiah.stok > 0) "Stok: ${hadiah.stok}" else "Stok habis",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = onTukar, enabled = aktif) { Text("Tukar") }
        }
    }
}

@Composable
private fun KartuPenukaran(
    item: Penukaran,
    isPetugas: Boolean,
    aktif: Boolean,
    onSelesai: () -> Unit,
    onBatalkan: () -> Unit,
    onHapus: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.namaHadiah,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                LabelStatus(item.status)
            }
            if (isPetugas) Text("Warga: ${item.namaWarga}")
            Text("${item.poinDipakai} poin  •  ${item.tanggal}")

            if (isPetugas) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    if (item.status == "pending") {
                        OutlinedButton(onClick = onBatalkan, enabled = aktif) { Text("Batalkan") }
                        Button(onClick = onSelesai, enabled = aktif) { Text("Selesai") }
                    } else {
                        TextButton(onClick = onHapus, enabled = aktif) { Text("Hapus") }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabelStatus(status: String) {
    val warna = when (status) {
        "selesai" -> MaterialTheme.colorScheme.primaryContainer
        "dibatalkan" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    Surface(color = warna, shape = MaterialTheme.shapes.small) {
        Text(
            status.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}