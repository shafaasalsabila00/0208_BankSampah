package com.example.banksampah.ui.setoran

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val indonesia = Locale.forLanguageTag("id-ID")

private fun formatAngka(angka: Number): String =
    NumberFormat.getNumberInstance(indonesia).format(angka)

private fun formatTanggal(tanggal: String): String =
    runCatching {
        LocalDate.parse(tanggal.take(10))
            .format(DateTimeFormatter.ofPattern("d MMM yyyy", indonesia))
    }.getOrDefault(tanggal)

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
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = state.tanggal,
                onValueChange = viewModel::onTanggalChange,
                label = { Text("Cari tanggal (YYYY-MM-DD)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (isPetugas) {
                Button(
                    onClick = viewModel::bukaTambah,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("+ Tambah Setoran")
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

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.daftar, key = { it.id }) { item ->
                    val berat = item.beratKg.toDoubleOrNull()?.let { formatAngka(it) } ?: item.beratKg

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.namaJenisSampah,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "$berat kg, ${formatTanggal(item.tanggal)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (isPetugas) Text("👤 ${item.namaWarga}")
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        "+${formatAngka(item.poinDidapat)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            item.fotoBukti?.let {
                                FotoPreview(it, Modifier.clip(RoundedCornerShape(14.dp)))
                            }
                            if (isPetugas) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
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
            text = { Text("Yakin ingin menghapus setoran ${item.namaWarga} tanggal ${formatTanggal(item.tanggal)}?") },
            confirmButton = { TextButton(onClick = viewModel::hapus) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = viewModel::batalHapus) { Text("Batal") } }
        )
    }
}