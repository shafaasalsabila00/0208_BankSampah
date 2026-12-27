package com.example.banksampah.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun WargaHomeScreen(
    nama: String,
    modifier: Modifier = Modifier,
    onProfil: () -> Unit = {},
    onSetoran: () -> Unit = {},
    onHadiah: () -> Unit = {},
    onPenukaran: () -> Unit = {},
    viewModel: WargaHomeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val menu = listOf("Setoran Saya", "Katalog Hadiah", "Riwayat Penukaran")

    LaunchedEffect(Unit) {
        viewModel.muatSaldo()
        viewModel.muatSetoran()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Beranda Warga", style = MaterialTheme.typography.headlineMedium)
        Text("Halo, $nama")

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Saldo Poin")
                Text(
                    state.saldoPoin?.toString() ?: "-",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = viewModel::muatSaldo) { Text("Coba lagi") }
        }

        Text("Setoran Terbaru", style = MaterialTheme.typography.titleMedium)

        if (state.isLoadingSetoran) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.errorSetoran?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = viewModel::muatSetoran) { Text("Coba lagi") }
        }

        if (!state.isLoadingSetoran && state.errorSetoran == null && state.setoranTerbaru.isEmpty()) {
            Text("Belum ada setoran.")
        }

        state.setoranTerbaru.forEach { item ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("${item.namaJenisSampah} • ${item.beratKg} kg")
                    Text("+${item.poinDidapat} poin")
                    Text(item.tanggal, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Text("Menu", style = MaterialTheme.typography.titleMedium)

        menu.forEach { judul ->
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        when (judul) {
                            "Setoran Saya" -> onSetoran()
                            "Katalog Hadiah" -> onHadiah()
                            "Riwayat Penukaran" -> onPenukaran()
                        }
                    }
            ) {
                Text(judul, modifier = Modifier.padding(16.dp))
            }
        }

        OutlinedButton(onClick = onProfil, modifier = Modifier.fillMaxWidth()) {
            Text("Profil")
        }
    }
}