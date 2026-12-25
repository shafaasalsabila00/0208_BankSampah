package com.example.banksampah.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun WargaHomeScreen(nama: String, modifier: Modifier = Modifier, onProfil: () -> Unit = {}) {
    val menu = listOf("Setoran Saya", "Katalog Hadiah", "Riwayat Penukaran")

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Beranda Warga", style = MaterialTheme.typography.headlineMedium)
        Text("Halo, $nama")
        menu.forEach { judul ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Text(judul, modifier = Modifier.padding(16.dp))
            }
        }

        OutlinedButton(onClick = onProfil, modifier = Modifier.fillMaxWidth()) {
            Text("Profil")
        }
    }
}