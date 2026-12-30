package com.example.pijatin.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataLayanan
import com.example.pijatin.uicontroller.route.DestinasiBeranda
import com.example.pijatin.viewmodel.BerandaViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusUiLayanan

// Beranda Pelanggan: daftar dan pencarian layanan (REQ-14, REQ-17)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    navigateToDetailLayanan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {},
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiBeranda.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        BodyLayanan(
            statusUiLayanan = viewModel.listLayanan,
            kataCari = viewModel.kataCari,
            onKataCariChange = viewModel::updateKataCari,
            onLayananClick = navigateToDetailLayanan,
            retryAction = viewModel::loadLayanan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

// Isi daftar layanan sesuai status data (dipakai juga oleh Kelola Layanan)
@Composable
fun BodyLayanan(
    statusUiLayanan: StatusUiLayanan,
    kataCari: String,
    onKataCariChange: (String) -> Unit,
    onLayananClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Kolom pencarian tetap tampil selama data dimuat ulang
        KolomCari(
            kataCari = kataCari,
            onKataCariChange = onKataCariChange,
            labelRes = R.string.cari_layanan,
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
        )

        when (statusUiLayanan) {
            is StatusUiLayanan.Loading -> LoadingScreen()

            is StatusUiLayanan.Success -> if (statusUiLayanan.layanan.isEmpty()) {
                TeksDataKosong()
            } else {
                DaftarLayanan(
                    itemLayanan = statusUiLayanan.layanan,
                    onLayananClick = { onLayananClick(it.id) }
                )
            }

            is StatusUiLayanan.Error -> ErrorScreen(
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// Daftar layanan
@Composable
fun DaftarLayanan(
    itemLayanan: List<DataLayanan>,
    onLayananClick: (DataLayanan) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(items = itemLayanan, key = { it.id }) { layanan ->
            ItemLayanan(
                layanan = layanan,
                modifier = Modifier
                    .padding(dimensionResource(id = R.dimen.padding_small))
                    .clickable { onLayananClick(layanan) }
            )
        }
    }
}

// Card satu layanan: nama, durasi, dan tarif
@Composable
fun ItemLayanan(
    layanan: DataLayanan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.card_elevation)
        )
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            Text(
                text = layanan.namaLayanan,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = stringResource(
                    R.string.label_durasi_tarif,
                    stringResource(R.string.format_durasi, layanan.durasiMenit),
                    formatRupiah(layanan.tarif)
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
