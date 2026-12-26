package com.example.banksampah.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.banksampah.data.local.SesiEvent
import com.example.banksampah.data.local.SessionManager
import com.example.banksampah.ui.auth.LoginScreen
import com.example.banksampah.ui.auth.LoginViewModel
import com.example.banksampah.ui.auth.RegisterScreen
import com.example.banksampah.ui.hadiah.HadiahScreen
import com.example.banksampah.ui.home.PetugasHomeScreen
import com.example.banksampah.ui.home.WargaHomeScreen
import com.example.banksampah.ui.jenissampah.JenisSampahScreen
import com.example.banksampah.ui.penukaran.PenukaranScreen
import com.example.banksampah.ui.profile.ProfileScreen
import com.example.banksampah.ui.setoran.SetoranScreen
import com.example.banksampah.ui.warga.DataWargaScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val session = remember { SessionManager(context) }

    val startDestination = remember {
        when {
            session.refreshToken == null -> "login"
            session.role == "petugas" -> "petugas_home"
            else -> "warga_home"
        }
    }

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {
        composable("login") {
            val loginViewModel: LoginViewModel = viewModel()
            val state by loginViewModel.uiState.collectAsState()

            LaunchedEffect(state.result) {
                state.result?.let { data ->
                    val tujuan = if (data.user.role == "petugas") "petugas_home" else "warga_home"
                    navController.navigate(tujuan) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            }

            LoginScreen(
                viewModel = loginViewModel,
                onRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(onSelesai = { navController.popBackStack() })
        }
        composable("petugas_home") {
            PetugasHomeScreen(
                nama = session.nama.orEmpty(),
                onProfil = { navController.navigate("profil") },
                onJenisSampah = { navController.navigate("jenis_sampah") },
                onSetoran = { navController.navigate("setoran") },
                onHadiah = { navController.navigate("hadiah") },
                onDataWarga = { navController.navigate("data_warga") },
                onPenukaran = { navController.navigate("penukaran") }
            )
        }
        composable("jenis_sampah") {
            JenisSampahScreen()
        }
        composable("setoran") {
            SetoranScreen(isPetugas = session.role == "petugas")
        }
        composable("hadiah") {
            HadiahScreen(isPetugas = session.role == "petugas")
        }
        composable("penukaran") {
            PenukaranScreen(isPetugas = session.role == "petugas")
        }
        composable("data_warga") {
            DataWargaScreen()
        }
        composable("warga_home") {
            WargaHomeScreen(
                nama = session.nama.orEmpty(),
                onProfil = { navController.navigate("profil") },
                onSetoran = { navController.navigate("setoran") },
                onHadiah = { navController.navigate("hadiah") },
                onPenukaran = { navController.navigate("penukaran") }
            )
        }
        composable("profil") {
            ProfileScreen(
                onLoggedOut = {
                    navController.navigate("login") {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        SesiEvent.berakhir.collect {
            navController.navigate("login") {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}