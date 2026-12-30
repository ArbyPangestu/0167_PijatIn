package com.example.pijatin.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataLayanan
import com.example.pijatin.uicontroller.route.DestinasiDetailLayanan
import com.example.pijatin.viewmodel.DetailLayananViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusUIDetailLayanan

// Detail layanan untuk Pelanggan beserta tombol Pesan (REQ-14)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailLayananScreen(
    navigateToPilihJadwal: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailLayananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiDetailLayanan.titleRes),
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
            when (val status = viewModel.statusUIDetail) {
                is StatusUIDetailLayanan.Loading -> LoadingScreen()

                is StatusUIDetailLayanan.Error -> ErrorScreen(retryAction = viewModel::getSatuLayanan)

                is StatusUIDetailLayanan.Success -> {
                    DetailDataLayanan(
                        layanan = status.satuLayanan,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Tombol Pesan menuju Pilih Jadwal
                    TombolProses(
                        teksRes = R.string.btn_pesan,
                        onClick = { navigateToPilihJadwal(status.satuLayanan.id) },
                        enabled = true,
                        sedangProses = false
                    )
                }
            }
        }
    }
}

// Card detail layanan: nama, deskripsi, durasi, dan tarif
@Composable
fun DetailDataLayanan(
    layanan: DataLayanan,
    modifier: Modifier = Modifier
) {
    KartuDetail(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            LogoBulat(modifier = Modifier.size(dimensionResource(id = R.dimen.logo_kecil_size)))
            Text(
                text = layanan.namaLayanan,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = layanan.deskripsi,
            style = MaterialTheme.typography.bodyLarge
        )
        HorizontalDivider(thickness = dimensionResource(id = R.dimen.divider_tebal))
        BarisDetailData(
            labelResID = R.string.label_detail_durasi,
            itemDetail = stringResource(R.string.format_durasi, layanan.durasiMenit)
        )
        BarisDetailData(
            labelResID = R.string.label_detail_tarif,
            itemDetail = formatRupiah(layanan.tarif)
        )
        Text(
            text = stringResource(R.string.keterangan_bayar_tunai),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
