package com.example.banksampah.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Profil", style = MaterialTheme.typography.headlineMedium)

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Nama: ${state.profil?.nama ?: state.nama}")
                Text("Peran: ${state.role}")

                state.profil?.let { profil ->
                    Text("Email: ${profil.email}")
                    Text("No. Telepon: ${profil.noTelepon?.ifBlank { null } ?: "-"}")
                    Text("Alamat: ${profil.alamat?.ifBlank { null } ?: "-"}")
                    if (profil.role == "warga") {
                        Text("Saldo Poin: ${profil.saldoPoin}")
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

        Button(
            onClick = { tampilDialog = true },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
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