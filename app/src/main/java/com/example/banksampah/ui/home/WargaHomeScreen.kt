package com.example.banksampah.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val namaTampil = nama.replaceFirstChar { it.uppercase() }

    LaunchedEffect(Unit) {
        viewModel.muatSaldo()
        viewModel.muatSetoran()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sapaan dan tombol profil
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Halo, $namaTampil 👋", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Yuk, pilah sampahmu hari ini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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

        // Kartu saldo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("♻️ Saldo poin kamu", style = MaterialTheme.typography.titleSmall)
                Text(
                    state.saldoPoin?.let { formatAngka(it) } ?: "-",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onPenukaran,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text("Tukar poin")
                }
            }
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = viewModel::muatSaldo) { Text("Coba lagi") }
        }

        // Menu
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MenuKotak("📦", "Setoran Saya", onSetoran, Modifier.weight(1f))
            MenuKotak("🎁", "Katalog Hadiah", onHadiah, Modifier.weight(1f))
            MenuKotak("🧾", "Riwayat Penukaran", onPenukaran, Modifier.weight(1f))
        }

        Text("Setoran terbaru", style = MaterialTheme.typography.titleMedium)

        if (state.isLoadingSetoran) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.errorSetoran?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = viewModel::muatSetoran) { Text("Coba lagi") }
        }

        if (!state.isLoadingSetoran && state.errorSetoran == null && state.setoranTerbaru.isEmpty()) {
            Text("Belum ada setoran. Antar sampah terpilahmu ke petugas untuk dapat poin.")
        }

        state.setoranTerbaru.forEach { item ->
            val berat = item.beratKg.toDoubleOrNull()?.let { formatAngka(it) } ?: item.beratKg

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.namaJenisSampah, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "$berat kg, ${formatTanggal(item.tanggal)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "+${formatAngka(item.poinDidapat)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuKotak(
    ikon: String,
    judul: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(onClick = onClick, modifier = modifier.height(108.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(ikon, fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text(judul, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        }
    }
}