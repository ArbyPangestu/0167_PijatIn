package com.example.pijatin.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataBukti
import com.example.pijatin.uicontroller.route.DestinasiBukti
import com.example.pijatin.uicontroller.route.DestinasiIsiBukti
import com.example.pijatin.viewmodel.BuktiViewModel
import com.example.pijatin.viewmodel.IsiBuktiViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusUiBukti
import com.example.pijatin.viewmodel.StatusUiIsiBukti
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Bukti Tersimpan: daftar berkas di penyimpanan lokal, dapat dibuka tanpa internet (REQ-64)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuktiScreen(
    navigateToIsiBukti: (String) -> Unit,
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {},
    viewModel: BuktiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiBukti.titleRes),
                canNavigateBack = false
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = dimensionResource(id = R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val status = viewModel.listBukti) {
                is StatusUiBukti.Loading -> LoadingScreen()

                // Gagal membaca penyimpanan lokal (REQ-66)
                is StatusUiBukti.Error -> {
                    Text(
                        text = stringResource(R.string.bukti_gagal_dibaca),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
                    )
                    ErrorScreen(retryAction = viewModel::loadBukti)
                }

                is StatusUiBukti.Success -> if (status.bukti.isEmpty()) {
                    Text(
                        text = stringResource(R.string.bukti_kosong),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
                    )
                } else {
                    LazyColumn {
                        items(items = status.bukti, key = { it.namaBerkas }) { bukti ->
                            ItemBukti(
                                bukti = bukti,
                                modifier = Modifier
                                    .padding(vertical = dimensionResource(id = R.dimen.padding_small))
                                    .clickable { navigateToIsiBukti(bukti.namaBerkas) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Card satu berkas bukti: nama berkas dan waktu disimpan
@Composable
fun ItemBukti(bukti: DataBukti, modifier: Modifier = Modifier) {
    val formatWaktu = stringResource(R.string.format_waktu_simpan)
    val locale = Locale.forLanguageTag(stringResource(R.string.locale_harga))

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.card_elevation)
        )
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column {
                Text(text = bukti.namaBerkas, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(
                        R.string.format_disimpan,
                        SimpleDateFormat(formatWaktu, locale).format(Date(bukti.terakhirDiubah))
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// Isi satu berkas bukti (REQ-65)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiBuktiScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IsiBuktiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiIsiBukti.titleRes),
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
            Text(
                text = viewModel.namaBerkas,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )

            when (val status = viewModel.statusIsi) {
                is StatusUiIsiBukti.Loading -> LoadingScreen()

                // Berkas gagal dibaca, aplikasi tetap berjalan (REQ-66)
                is StatusUiIsiBukti.Error -> {
                    Text(
                        text = stringResource(R.string.bukti_gagal_dibaca),
                        color = MaterialTheme.colorScheme.error
                    )
                    ErrorScreen(retryAction = viewModel::bacaBukti)
                }

                is StatusUiIsiBukti.Success -> Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(
                        text = status.isi,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
                    )
                }
            }
        }
    }
}
