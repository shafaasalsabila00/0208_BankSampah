package com.example.banksampah.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.clickable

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

    LaunchedEffect(Unit) { viewModel.muatSaldo() }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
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