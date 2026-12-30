package com.example.pijatin.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataJadwal
import com.example.pijatin.modeldata.DataLayanan
import com.example.pijatin.uicontroller.route.DestinasiFormPesanan
import com.example.pijatin.viewmodel.FormPesananViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.StatusUiRingkasan
import kotlinx.coroutines.launch

// Form Pemesanan: ringkasan layanan dan jadwal, lalu data diri Pelanggan (REQ-36 sampai 41)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPesananScreen(
    navigateToDetailPesanan: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormPesananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiFormPesanan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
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
            when (val status = viewModel.statusRingkasan) {
                is StatusUiRingkasan.Loading -> LoadingScreen()

                is StatusUiRingkasan.Error -> ErrorScreen(retryAction = viewModel::loadRingkasan)

                is StatusUiRingkasan.Success -> {
                    RingkasanPesanan(
                        layanan = status.layanan,
                        jadwal = status.jadwal,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Jadwal sudah diambil orang lain sebelum form dibuka
                    if (status.jadwal == null) {
                        Text(
                            text = stringResource(R.string.jadwal_tidak_tersedia),
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.judul_data_diri),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )

                        FormDataDiri(
                            uiState = viewModel.uiStateDataDiri,
                            onValueChange = viewModel::updateUiState,
                            enabled = viewModel.statusKirim !is StatusSimpan.Loading,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Pesan dari server, contoh: "Jadwal sudah dipesan, silakan pilih jadwal lain"
                        PesanGagal(statusSimpan = viewModel.statusKirim)

                        TombolProses(
                            teksRes = R.string.btn_kirim_pesanan,
                            onClick = {
                                coroutineScope.launch {
                                    // Pindah ke Detail Pesanan hanya jika pesanan berhasil dibuat
                                    if (viewModel.kirimPesanan()) {
                                        navigateToDetailPesanan(viewModel.idPesananBaru)
                                    }
                                }
                            },
                            enabled = viewModel.uiStateDataDiri.isEntryValid,
                            sedangProses = viewModel.statusKirim is StatusSimpan.Loading
                        )
                    }
                }
            }
        }
    }
}

// Ringkasan layanan dan jadwal yang dipilih
@Composable
fun RingkasanPesanan(
    layanan: DataLayanan,
    jadwal: DataJadwal?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            BarisDetailData(labelResID = R.string.label_detail_layanan, itemDetail = layanan.namaLayanan)
            BarisDetailData(
                labelResID = R.string.label_detail_durasi,
                itemDetail = stringResource(R.string.format_durasi, layanan.durasiMenit)
            )
            BarisDetailData(labelResID = R.string.label_detail_tarif, itemDetail = formatRupiah(layanan.tarif))
            if (jadwal != null) {
                BarisDetailData(
                    labelResID = R.string.label_detail_terapis,
                    itemDetail = stringResource(R.string.format_terapis, jadwal.namaTerapis, labelGender(jadwal.gender))
                )
                BarisDetailData(labelResID = R.string.label_detail_tanggal, itemDetail = formatTanggal(jadwal.tanggal))
                BarisDetailData(labelResID = R.string.label_detail_jam, itemDetail = jadwal.jam)
            }
            Text(
                text = stringResource(R.string.keterangan_bayar_tunai),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
