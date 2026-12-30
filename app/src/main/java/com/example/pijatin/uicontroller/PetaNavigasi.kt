package com.example.pijatin.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pijatin.modeldata.PeranPengguna
import com.example.pijatin.uicontroller.route.DestinasiBeranda
import com.example.pijatin.uicontroller.route.DestinasiBukti
import com.example.pijatin.uicontroller.route.DestinasiDashboard
import com.example.pijatin.uicontroller.route.DestinasiDetailLayanan
import com.example.pijatin.uicontroller.route.DestinasiDetailPesanan
import com.example.pijatin.uicontroller.route.DestinasiFormPesanan
import com.example.pijatin.uicontroller.route.DestinasiIsiBukti
import com.example.pijatin.uicontroller.route.DestinasiLogin
import com.example.pijatin.uicontroller.route.DestinasiPilihJadwal
import com.example.pijatin.uicontroller.route.DestinasiProfil
import com.example.pijatin.uicontroller.route.DestinasiRegister
import com.example.pijatin.uicontroller.route.DestinasiRiwayat
import com.example.pijatin.uicontroller.route.DestinasiSplash
import com.example.pijatin.uicontroller.route.DestinasiUbahAlamat
import com.example.pijatin.view.BerandaScreen
import com.example.pijatin.view.BuktiScreen
import com.example.pijatin.view.DashboardAdminScreen
import com.example.pijatin.view.DetailLayananScreen
import com.example.pijatin.view.DetailPesananScreen
import com.example.pijatin.view.FormPesananScreen
import com.example.pijatin.view.IsiBuktiScreen
import com.example.pijatin.view.LoginScreen
import com.example.pijatin.view.PelangganBottomBar
import com.example.pijatin.view.PilihJadwalScreen
import com.example.pijatin.view.ProfilScreen
import com.example.pijatin.view.RegisterScreen
import com.example.pijatin.view.RiwayatScreen
import com.example.pijatin.view.SplashScreen
import com.example.pijatin.view.UbahAlamatScreen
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

    // Pindah menu bawah Pelanggan tanpa menumpuk halaman
    fun bukaMenuPelanggan(route: String) {
        navController.navigate(route) {
            popUpTo(DestinasiBeranda.route)
            launchSingleTop = true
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

        // ===== Pelanggan =====

        // Beranda: daftar layanan
        composable(DestinasiBeranda.route) {
            BerandaScreen(
                navigateToDetailLayanan = { navController.navigate("${DestinasiDetailLayanan.route}/$it") },
                bottomBar = { PelangganBottomBar(DestinasiBeranda.route, ::bukaMenuPelanggan) }
            )
        }

        // Detail layanan, tombol Pesan menuju Pilih Jadwal
        composable(
            DestinasiDetailLayanan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailLayanan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailLayananScreen(
                navigateToPilihJadwal = { navController.navigate("${DestinasiPilihJadwal.route}/$it") },
                navigateBack = { navController.navigateUp() }
            )
        }

        // Pilih jadwal tersedia
        composable(
            DestinasiPilihJadwal.routeWithArgs,
            arguments = listOf(navArgument(DestinasiPilihJadwal.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            PilihJadwalScreen(
                navigateToFormPesanan = { idLayanan, idJadwal ->
                    navController.navigate("${DestinasiFormPesanan.route}/$idLayanan/$idJadwal")
                },
                navigateBack = { navController.navigateUp() }
            )
        }

        // Form pemesanan, setelah berhasil membuka detail pesanan dan menghapus halaman pemesanan
        composable(
            DestinasiFormPesanan.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiFormPesanan.layananIdArg) { type = NavType.IntType },
                navArgument(DestinasiFormPesanan.jadwalIdArg) { type = NavType.IntType }
            )
        ) {
            FormPesananScreen(
                navigateToDetailPesanan = {
                    navController.navigate("${DestinasiDetailPesanan.route}/$it") {
                        popUpTo(DestinasiBeranda.route)
                    }
                },
                navigateBack = { navController.navigateUp() }
            )
        }

        // Riwayat pesanan
        composable(DestinasiRiwayat.route) {
            RiwayatScreen(
                navigateToDetailPesanan = { navController.navigate("${DestinasiDetailPesanan.route}/$it") },
                bottomBar = { PelangganBottomBar(DestinasiRiwayat.route, ::bukaMenuPelanggan) }
            )
        }

        // Detail pesanan Pelanggan
        composable(
            DestinasiDetailPesanan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailPesanan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailPesananScreen(
                navigateToUbahAlamat = { navController.navigate("${DestinasiUbahAlamat.route}/$it") },
                navigateBack = { navController.navigateUp() }
            )
        }

        // Ubah alamat, setelah berhasil membuka ulang detail agar data terbaru dimuat
        composable(
            DestinasiUbahAlamat.routeWithArgs,
            arguments = listOf(navArgument(DestinasiUbahAlamat.itemIdArg) {
                type = NavType.IntType
            })
        ) { backStackEntry ->
            val idPesanan = backStackEntry.arguments?.getInt(DestinasiUbahAlamat.itemIdArg) ?: 0
            UbahAlamatScreen(
                navigateBack = {
                    navController.navigate("${DestinasiDetailPesanan.route}/$idPesanan") {
                        popUpTo(DestinasiDetailPesanan.routeWithArgs) { inclusive = true }
                    }
                },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // Bukti tersimpan (penyimpanan lokal)
        composable(DestinasiBukti.route) {
            BuktiScreen(
                navigateToIsiBukti = { navController.navigate("${DestinasiIsiBukti.route}/$it") },
                bottomBar = { PelangganBottomBar(DestinasiBukti.route, ::bukaMenuPelanggan) }
            )
        }

        // Isi satu berkas bukti
        composable(
            DestinasiIsiBukti.routeWithArgs,
            arguments = listOf(navArgument(DestinasiIsiBukti.itemNamaArg) {
                type = NavType.StringType
            })
        ) {
            IsiBuktiScreen(navigateBack = { navController.navigateUp() })
        }

        // Profil Pelanggan dan tombol Keluar
        composable(DestinasiProfil.route) {
            ProfilScreen(
                bottomBar = { PelangganBottomBar(DestinasiProfil.route, ::bukaMenuPelanggan) }
            )
        }

        // ===== Admin =====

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
