package com.example.banksampah.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProfileScreen(
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var tampilDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.muatProfil() }

    LaunchedEffect(state.loggedOut) {
        if (state.loggedOut) onLoggedOut()
    }

    val nama = (state.profil?.nama ?: state.nama).replaceFirstChar { it.uppercase() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(96.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(nama.take(1), style = MaterialTheme.typography.displaySmall)
            }
        }

        Text(nama, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                state.role.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        state.profil?.let { profil ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    BarisInfo("Email", profil.email)
                    HorizontalDivider()
                    BarisInfo("No. telepon", profil.noTelepon?.ifBlank { null } ?: "-")
                    HorizontalDivider()
                    BarisInfo("Alamat", profil.alamat?.ifBlank { null } ?: "-")
                    if (profil.role == "warga") {
                        HorizontalDivider()
                        val poin = NumberFormat
                            .getNumberInstance(Locale.forLanguageTag("id-ID"))
                            .format(profil.saldoPoin)
                        BarisInfo("Saldo poin", poin)
                    }
                }
            }
        }

        if (state.isLoadingProfil) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.errorProfil?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = viewModel::muatProfil) { Text("Coba lagi") }
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        OutlinedButton(
            onClick = { tampilDialog = true },
            enabled = !state.isLoading,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (state.isLoading) "Memproses..." else "Logout")
        }
    }

    if (tampilDialog) {
        AlertDialog(
            onDismissRequest = { tampilDialog = false },
            title = { Text("Logout") },
            text = { Text("Yakin ingin keluar?") },
            confirmButton = {
                TextButton(onClick = {
                    tampilDialog = false
                    viewModel.logout()
                }) { Text("Ya, keluar") }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun BarisInfo(label: String, isi: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(isi, style = MaterialTheme.typography.bodyLarge)
    }
}