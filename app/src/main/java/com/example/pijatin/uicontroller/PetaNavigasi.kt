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
import com.example.pijatin.uicontroller.route.DestinasiDetailJadwal
import com.example.pijatin.uicontroller.route.DestinasiDetailLayanan
import com.example.pijatin.uicontroller.route.DestinasiDetailLayananAdmin
import com.example.pijatin.uicontroller.route.DestinasiDetailPengguna
import com.example.pijatin.uicontroller.route.DestinasiDetailPesanan
import com.example.pijatin.uicontroller.route.DestinasiDetailPesananAdmin
import com.example.pijatin.uicontroller.route.DestinasiDetailTerapis
import com.example.pijatin.uicontroller.route.DestinasiEditJadwal
import com.example.pijatin.uicontroller.route.DestinasiEditLayanan
import com.example.pijatin.uicontroller.route.DestinasiEditPengguna
import com.example.pijatin.uicontroller.route.DestinasiEditTerapis
import com.example.pijatin.uicontroller.route.DestinasiEntryJadwal
import com.example.pijatin.uicontroller.route.DestinasiEntryLayanan
import com.example.pijatin.uicontroller.route.DestinasiEntryPengguna
import com.example.pijatin.uicontroller.route.DestinasiEntryTerapis
import com.example.pijatin.uicontroller.route.DestinasiFormPesanan
import com.example.pijatin.uicontroller.route.DestinasiIsiBukti
import com.example.pijatin.uicontroller.route.DestinasiKelolaJadwal
import com.example.pijatin.uicontroller.route.DestinasiKelolaLayanan
import com.example.pijatin.uicontroller.route.DestinasiKelolaPengguna
import com.example.pijatin.uicontroller.route.DestinasiKelolaPesanan
import com.example.pijatin.uicontroller.route.DestinasiKelolaTerapis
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
import com.example.pijatin.view.DetailJadwalScreen
import com.example.pijatin.view.DetailLayananAdminScreen
import com.example.pijatin.view.DetailLayananScreen
import com.example.pijatin.view.DetailPenggunaScreen
import com.example.pijatin.view.DetailPesananAdminScreen
import com.example.pijatin.view.DetailPesananScreen
import com.example.pijatin.view.DetailTerapisScreen
import com.example.pijatin.view.EditJadwalScreen
import com.example.pijatin.view.EditLayananScreen
import com.example.pijatin.view.EditPenggunaScreen
import com.example.pijatin.view.EditTerapisScreen
import com.example.pijatin.view.EntryJadwalScreen
import com.example.pijatin.view.EntryLayananScreen
import com.example.pijatin.view.EntryPenggunaScreen
import com.example.pijatin.view.EntryTerapisScreen
import com.example.pijatin.view.FormPesananScreen
import com.example.pijatin.view.IsiBuktiScreen
import com.example.pijatin.view.KelolaJadwalScreen
import com.example.pijatin.view.KelolaLayananScreen
import com.example.pijatin.view.KelolaPenggunaScreen
import com.example.pijatin.view.KelolaPesananScreen
import com.example.pijatin.view.KelolaTerapisScreen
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

    // Kembali ke halaman daftar Admin setelah simpan atau hapus, daftar dimuat ulang tanpa menumpuk halaman
    fun kembaliKeDaftar(routeDaftar: String) {
        navController.navigate(routeDaftar) {
            popUpTo(routeDaftar) { inclusive = true }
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

        // Dashboard Admin: menu pengelolaan data
        composable(DestinasiDashboard.route) {
            DashboardAdminScreen(
                navigateToKelolaLayanan = { navController.navigate(DestinasiKelolaLayanan.route) },
                navigateToKelolaTerapis = { navController.navigate(DestinasiKelolaTerapis.route) },
                navigateToKelolaJadwal = { navController.navigate(DestinasiKelolaJadwal.route) },
                navigateToKelolaPesanan = { navController.navigate(DestinasiKelolaPesanan.route) },
                navigateToKelolaPengguna = { navController.navigate(DestinasiKelolaPengguna.route) }
            )
        }

        // --- Kelola Layanan ---
        composable(DestinasiKelolaLayanan.route) {
            KelolaLayananScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntryLayanan.route) },
                navigateToItemDetail = { navController.navigate("${DestinasiDetailLayananAdmin.route}/$it") },
                navigateBack = { navController.navigateUp() }
            )
        }

        composable(DestinasiEntryLayanan.route) {
            EntryLayananScreen(
                navigateBack = { kembaliKeDaftar(DestinasiKelolaLayanan.route) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiDetailLayananAdmin.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailLayananAdmin.itemIdArg) { type = NavType.IntType })
        ) {
            DetailLayananAdminScreen(
                navigateToEditItem = { navController.navigate("${DestinasiEditLayanan.route}/$it") },
                navigateBack = { kembaliKeDaftar(DestinasiKelolaLayanan.route) },
                navigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiEditLayanan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditLayanan.itemIdArg) { type = NavType.IntType })
        ) {
            EditLayananScreen(
                navigateBack = { kembaliKeDaftar(DestinasiKelolaLayanan.route) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // --- Kelola Terapis ---
        composable(DestinasiKelolaTerapis.route) {
            KelolaTerapisScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntryTerapis.route) },
                navigateToItemDetail = { navController.navigate("${DestinasiDetailTerapis.route}/$it") },
                navigateBack = { navController.navigateUp() }
            )
        }

        composable(DestinasiEntryTerapis.route) {
            EntryTerapisScreen(
                navigateBack = { kembaliKeDaftar(DestinasiKelolaTerapis.route) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiDetailTerapis.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailTerapis.itemIdArg) { type = NavType.IntType })
        ) {
            DetailTerapisScreen(
                navigateToEditItem = { navController.navigate("${DestinasiEditTerapis.route}/$it") },
                navigateBack = { kembaliKeDaftar(DestinasiKelolaTerapis.route) },
                navigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiEditTerapis.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditTerapis.itemIdArg) { type = NavType.IntType })
        ) {
            EditTerapisScreen(
                navigateBack = { kembaliKeDaftar(DestinasiKelolaTerapis.route) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // --- Kelola Jadwal ---
        composable(DestinasiKelolaJadwal.route) {
            KelolaJadwalScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntryJadwal.route) },
                navigateToItemDetail = { navController.navigate("${DestinasiDetailJadwal.route}/$it") },
                navigateBack = { navController.navigateUp() }
            )
        }

        composable(DestinasiEntryJadwal.route) {
            EntryJadwalScreen(
                navigateBack = { kembaliKeDaftar(DestinasiKelolaJadwal.route) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiDetailJadwal.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailJadwal.itemIdArg) { type = NavType.IntType })
        ) {
            DetailJadwalScreen(
                navigateToEditItem = { navController.navigate("${DestinasiEditJadwal.route}/$it") },
                navigateBack = { kembaliKeDaftar(DestinasiKelolaJadwal.route) },
                navigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiEditJadwal.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditJadwal.itemIdArg) { type = NavType.IntType })
        ) {
            EditJadwalScreen(
                navigateBack = { kembaliKeDaftar(DestinasiKelolaJadwal.route) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // --- Kelola Pesanan ---
        composable(DestinasiKelolaPesanan.route) {
            KelolaPesananScreen(
                navigateToItemDetail = { navController.navigate("${DestinasiDetailPesananAdmin.route}/$it") },
                navigateBack = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiDetailPesananAdmin.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailPesananAdmin.itemIdArg) { type = NavType.IntType })
        ) {
            DetailPesananAdminScreen(
                navigateBack = { kembaliKeDaftar(DestinasiKelolaPesanan.route) },
                navigateUp = { navController.navigateUp() }
            )
        }

        // --- Kelola Pengguna ---
        composable(DestinasiKelolaPengguna.route) {
            KelolaPenggunaScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntryPengguna.route) },
                navigateToItemDetail = { navController.navigate("${DestinasiDetailPengguna.route}/$it") },
                navigateBack = { navController.navigateUp() }
            )
        }

        composable(DestinasiEntryPengguna.route) {
            EntryPenggunaScreen(
                navigateBack = { kembaliKeDaftar(DestinasiKelolaPengguna.route) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiDetailPengguna.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailPengguna.itemIdArg) { type = NavType.IntType })
        ) {
            DetailPenggunaScreen(
                navigateToEditItem = { navController.navigate("${DestinasiEditPengguna.route}/$it") },
                navigateBack = { kembaliKeDaftar(DestinasiKelolaPengguna.route) },
                navigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiEditPengguna.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditPengguna.itemIdArg) { type = NavType.IntType })
        ) {
            EditPenggunaScreen(
                navigateBack = { kembaliKeDaftar(DestinasiKelolaPengguna.route) },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
