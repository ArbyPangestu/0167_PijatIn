package com.example.pijatin.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.StatusPesanan
import com.example.pijatin.uicontroller.route.DestinasiDetailPesananAdmin
import com.example.pijatin.uicontroller.route.DestinasiKelolaPesanan
import com.example.pijatin.viewmodel.DetailPesananAdminViewModel
import com.example.pijatin.viewmodel.KelolaPesananViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.StatusUIDetailPesanan
import kotlinx.coroutines.launch

// Kelola Pesanan: cari nama Pelanggan, filter tanggal jadwal dan status (REQ-47, REQ-51)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaPesananScreen(
    navigateToItemDetail: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KelolaPesananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // Memuat ulang setiap kali halaman tampil, agar status terbaru dari detail ikut tampil
    LaunchedEffect(Unit) {
        viewModel.loadPesanan()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiKelolaPesanan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        BodyPesanan(
            statusUiPesanan = viewModel.listPesanan,
            kataCari = viewModel.kataCari,
            onKataCariChange = viewModel::updateKataCari,
            labelCariRes = R.string.cari_pesanan_admin,
            filterStatus = viewModel.filterStatus,
            onFilterStatusChange = viewModel::updateFilterStatus,
            onPesananClick = navigateToItemDetail,
            retryAction = viewModel::loadPesanan,
            filterTambahan = {
                FilterTanggal(
                    tanggal = viewModel.filterTanggal,
                    onTanggalChange = viewModel::updateFilterTanggal
                )
            },
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

// Detail pesanan Admin dengan tombol sesuai status (REQ-48 sampai 50)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPesananAdminScreen(
    navigateBack: () -> Unit,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailPesananAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var konfirmasiBatal by rememberSaveable { mutableStateOf(false) }
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiDetailPesananAdmin.titleRes),
                canNavigateBack = true,
                navigateUp = navigateUp
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val status = viewModel.statusUIDetail) {
                is StatusUIDetailPesanan.Loading -> LoadingScreen()

                is StatusUIDetailPesanan.Error -> ErrorScreen(retryAction = viewModel::getSatuPesanan)

                is StatusUIDetailPesanan.Success -> {
                    val pesanan = status.satuPesanan
                    val sedangProses = viewModel.statusAksi is StatusSimpan.Loading

                    DetailDataPesanan(pesanan = pesanan, modifier = Modifier.fillMaxWidth())

                    // Pesan dari server, contoh: perubahan status tidak sah
                    PesanGagal(statusSimpan = viewModel.statusAksi)

                    when (pesanan.status) {
                        // Menunggu: Konfirmasi atau Batalkan
                        StatusPesanan.MENUNGGU -> {
                            TombolProses(
                                teksRes = R.string.btn_konfirmasi,
                                onClick = { coroutineScope.launch { viewModel.ubahStatus(StatusPesanan.DIKONFIRMASI) } },
                                enabled = true,
                                sedangProses = sedangProses
                            )
                            TombolBatalAdmin(enabled = !sedangProses, onClick = { konfirmasiBatal = true })
                        }

                        // Dikonfirmasi: Selesai (sudah dibayar tunai) atau Batalkan
                        StatusPesanan.DIKONFIRMASI -> {
                            TombolProses(
                                teksRes = R.string.btn_selesai,
                                onClick = { coroutineScope.launch { viewModel.ubahStatus(StatusPesanan.SELESAI) } },
                                enabled = true,
                                sedangProses = sedangProses
                            )
                            TombolBatalAdmin(enabled = !sedangProses, onClick = { konfirmasiBatal = true })
                        }

                        // Dibatalkan: hanya dapat dihapus
                        StatusPesanan.DIBATALKAN -> TombolHapus(
                            sedangProses = sedangProses,
                            onClick = { konfirmasiHapus = true }
                        )

                        // Selesai: tidak ada perubahan status
                        else -> Text(
                            text = stringResource(R.string.keterangan_pesanan_selesai),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }

    // Konfirmasi sebelum membatalkan; jadwal kembali tersedia (REQ-49)
    if (konfirmasiBatal) {
        DeleteConfirmationDialog(
            pesanRes = R.string.tanya_batal_pesanan,
            onDeleteConfirm = {
                konfirmasiBatal = false
                coroutineScope.launch { viewModel.ubahStatus(StatusPesanan.DIBATALKAN) }
            },
            onDeleteCancel = { konfirmasiBatal = false }
        )
    }

    // Konfirmasi sebelum menghapus pesanan dibatalkan (REQ-50)
    if (konfirmasiHapus) {
        DeleteConfirmationDialog(
            pesanRes = R.string.tanya_hapus_pesanan,
            onDeleteConfirm = {
                konfirmasiHapus = false
                coroutineScope.launch { if (viewModel.hapusSatuPesanan()) navigateBack() }
            },
            onDeleteCancel = { konfirmasiHapus = false }
        )
    }
}

// Tombol Batalkan pesanan berwarna merah
@Composable
fun TombolBatalAdmin(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        border = BorderStroke(dimensionResource(id = R.dimen.divider_tebal), MaterialTheme.colorScheme.error),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(id = R.dimen.tinggi_tombol))
    ) {
        Text(stringResource(R.string.btn_batalkan))
    }
}
