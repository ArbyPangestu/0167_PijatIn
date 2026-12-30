package com.example.pijatin.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pijatin.modeldata.PeranPengguna
import com.example.pijatin.uicontroller.route.DestinasiBeranda
import com.example.pijatin.uicontroller.route.DestinasiDashboard
import com.example.pijatin.uicontroller.route.DestinasiLogin
import com.example.pijatin.uicontroller.route.DestinasiRegister
import com.example.pijatin.uicontroller.route.DestinasiSplash
import com.example.pijatin.view.BerandaScreen
import com.example.pijatin.view.DashboardAdminScreen
import com.example.pijatin.view.LoginScreen
import com.example.pijatin.view.RegisterScreen
import com.example.pijatin.view.SplashScreen
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.SesiViewModel

// Halaman yang boleh dibuka tanpa sesi login
private val ruteTanpaSesi = listOf(DestinasiSplash.route, DestinasiLogin.route, DestinasiRegister.route)

@Composable
fun PijatInApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val adaSesi by sesiViewModel.adaSesi.collectAsStateWithLifecycle()

    // Sesi terhapus (Keluar atau refresh token tidak berlaku): buka Login dan hapus riwayat halaman
    LaunchedEffect(adaSesi) {
        val ruteSekarang = navController.currentDestination?.route
        if (!adaSesi && ruteSekarang != null && ruteSekarang !in ruteTanpaSesi) {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    HostNavigasi(navController = navController, modifier = modifier)
}

// Mengatur perpindahan antar halaman
@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    // Membuka halaman utama sesuai peran lalu menghapus halaman sebelumnya dari riwayat
    fun bukaHalamanPeran(peran: String) {
        val tujuan = if (peran == PeranPengguna.ADMIN) DestinasiDashboard.route else DestinasiBeranda.route
        navController.navigate(tujuan) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiSplash.route,
        modifier = modifier
    ) {
        // Splash: memeriksa sesi lalu membuka Login, Dashboard Admin, atau Beranda Pelanggan
        composable(DestinasiSplash.route) {
            SplashScreen(
                navigateToLogin = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                },
                navigateToDashboardAdmin = { bukaHalamanPeran(PeranPengguna.ADMIN) },
                navigateToBerandaPelanggan = { bukaHalamanPeran(PeranPengguna.PELANGGAN) }
            )
        }

        // Login, setelah berhasil membuka halaman sesuai peran
        composable(DestinasiLogin.route) {
            LoginScreen(
                navigateToBeranda = { peran -> bukaHalamanPeran(peran) },
                navigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }

        // Registrasi, setelah berhasil kembali ke login
        composable(DestinasiRegister.route) {
            RegisterScreen(navigateBack = { navController.popBackStack() })
        }

        // Beranda Pelanggan
        composable(DestinasiBeranda.route) {
            BerandaScreen(navigateToDetailLayanan = {})
        }

        // Dashboard Admin
        composable(DestinasiDashboard.route) {
            DashboardAdminScreen(
                navigateToKelolaLayanan = {},
                navigateToKelolaTerapis = {},
                navigateToKelolaJadwal = {},
                navigateToKelolaPesanan = {},
                navigateToKelolaPengguna = {}
            )
        }
    }
}
