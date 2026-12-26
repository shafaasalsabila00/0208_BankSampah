package com.example.banksampah.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PetugasHomeScreen(
    nama: String,
    modifier: Modifier = Modifier,
    onProfil: () -> Unit = {},
    onJenisSampah: () -> Unit = {},
    onSetoran: () -> Unit = {},
    onHadiah: () -> Unit = {},
    onDataWarga: () -> Unit = {},
    onPenukaran: () -> Unit = {}
) {
    val menu = listOf("Jenis Sampah", "Setoran", "Hadiah", "Penukaran", "Data Warga")

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Beranda Petugas", style = MaterialTheme.typography.headlineMedium)
        Text("Halo, $nama")
        menu.forEach { judul ->
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        when (judul) {
                            "Jenis Sampah" -> onJenisSampah()
                            "Setoran" -> onSetoran()
                            "Hadiah" -> onHadiah()
                            "Penukaran" -> onPenukaran()
                            "Data Warga" -> onDataWarga()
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