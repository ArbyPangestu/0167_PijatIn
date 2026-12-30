package com.example.pijatin.view

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataPesanan
import com.example.pijatin.modeldata.StatusPesanan
import com.example.pijatin.uicontroller.route.DestinasiRiwayat
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.RiwayatViewModel
import com.example.pijatin.viewmodel.StatusUiPesanan

// Riwayat Pesanan Pelanggan: pencarian nama layanan dan filter status (REQ-43, REQ-46)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatScreen(
    navigateToDetailPesanan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {},
    viewModel: RiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // Memuat ulang setiap kali halaman tampil, contoh setelah pesanan dibatalkan di detail
    LaunchedEffect(Unit) {
        viewModel.loadPesanan()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiRiwayat.titleRes),
                canNavigateBack = false
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        BodyPesanan(
            statusUiPesanan = viewModel.listPesanan,
            kataCari = viewModel.kataCari,
            onKataCariChange = viewModel::updateKataCari,
            labelCariRes = R.string.cari_riwayat,
            filterStatus = viewModel.filterStatus,
            onFilterStatusChange = viewModel::updateFilterStatus,
            onPesananClick = navigateToDetailPesanan,
            retryAction = viewModel::loadPesanan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

// Isi daftar pesanan dengan pencarian dan filter status (dipakai juga oleh Kelola Pesanan)
@Composable
fun BodyPesanan(
    statusUiPesanan: StatusUiPesanan,
    kataCari: String,
    onKataCariChange: (String) -> Unit,
    @StringRes labelCariRes: Int,
    filterStatus: String,
    onFilterStatusChange: (String) -> Unit,
    onPesananClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    filterTambahan: @Composable () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(horizontal = dimensionResource(id = R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        KolomCari(
            kataCari = kataCari,
            onKataCariChange = onKataCariChange,
            labelRes = labelCariRes,
            modifier = Modifier.padding(top = dimensionResource(id = R.dimen.padding_small))
        )

        filterTambahan()

        // Filter status pesanan
        FilterPilihan(
            pilihan = listOf("" to stringResource(R.string.semua)) +
                    StatusPesanan.pilihanStatus.map { it to labelStatusPesanan(it) },
            dipilih = filterStatus,
            onPilih = onFilterStatusChange
        )

        when (statusUiPesanan) {
            is StatusUiPesanan.Loading -> LoadingScreen()

            is StatusUiPesanan.Error -> ErrorScreen(
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )

            is StatusUiPesanan.Success -> if (statusUiPesanan.pesanan.isEmpty()) {
                TeksDataKosong()
            } else {
                LazyColumn {
                    items(items = statusUiPesanan.pesanan, key = { it.id }) { pesanan ->
                        ItemPesanan(
                            pesanan = pesanan,
                            modifier = Modifier
                                .padding(vertical = dimensionResource(id = R.dimen.padding_small))
                                .clickable { onPesananClick(pesanan.id) }
                        )
                    }
                }
            }
        }
    }
}

// Card satu pesanan: nomor, layanan, jadwal, Pelanggan, dan status
@Composable
fun ItemPesanan(
    pesanan: DataPesanan,
    modifier: Modifier = Modifier
) {
    KartuDaftar(modifier = modifier) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_extra_small))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.format_nomor_pesanan, pesanan.id),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                LabelStatus(
                    teks = labelStatusPesanan(pesanan.status),
                    warna = warnaStatusPesanan(pesanan.status)
                )
            }
            Text(
                text = pesanan.namaLayanan,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.format_jadwal, formatTanggal(pesanan.tanggal), pesanan.jam),
                style = MaterialTheme.typography.bodyLarge
            )
            pesanan.namaPelanggan?.let { nama ->
                Text(
                    text = nama,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = formatRupiah(pesanan.tarif),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
