package com.example.banksampah.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class MenuPetugas(
    val ikon: String,
    val judul: String,
    val keterangan: String,
    val onClick: () -> Unit
)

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
    val namaTampil = nama.replaceFirstChar { it.uppercase() }
    val menu = listOf(
        MenuPetugas("⚖️", "Setoran", "Catat sampah masuk", onSetoran),
        MenuPetugas("♻️", "Jenis Sampah", "Atur poin per kg", onJenisSampah),
        MenuPetugas("🎁", "Hadiah", "Kelola stok", onHadiah),
        MenuPetugas("🧾", "Penukaran", "Proses hadiah", onPenukaran),
        MenuPetugas("👥", "Data Warga", "Kelola nasabah", onDataWarga)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Row(
                modifier = Modifier.padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Halo, $namaTampil 👋", style = MaterialTheme.typography.headlineSmall)
                    Text("Petugas Bank Sampah", style = MaterialTheme.typography.bodyMedium)
                }
                Surface(
                    onClick = onProfil,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(namaTampil.take(1), style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }

        Text("Menu kelola", style = MaterialTheme.typography.titleMedium)

        menu.chunked(2).forEach { baris ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                baris.forEach { item ->
                    ElevatedCard(
                        onClick = item.onClick,
                        modifier = Modifier.weight(1f).heightIn(min = 130.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(item.ikon, fontSize = 32.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                item.judul,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(item.keterangan, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (baris.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}