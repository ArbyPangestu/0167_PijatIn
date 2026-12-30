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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataJadwal
import com.example.pijatin.modeldata.GenderTerapis
import com.example.pijatin.uicontroller.route.DestinasiPilihJadwal
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.PilihJadwalViewModel
import com.example.pijatin.viewmodel.StatusUiJadwal

// Pilih Jadwal: filter tanggal dan gender terapis, hanya jadwal tersedia (REQ-33)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilihJadwalScreen(
    navigateToFormPesanan: (Int, Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PilihJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiPilihJadwal.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = dimensionResource(id = R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            // Filter tanggal, bisa dikosongkan untuk melihat semua tanggal
            Row(verticalAlignment = Alignment.CenterVertically) {
                TanggalField(
                    value = viewModel.filterTanggal,
                    onDateSelected = viewModel::updateFilterTanggal,
                    labelRes = R.string.filter_tanggal,
                    modifier = Modifier.weight(1f)
                )
                if (viewModel.filterTanggal.isNotBlank()) {
                    TextButton(onClick = { viewModel.updateFilterTanggal("") }) {
                        Text(stringResource(R.string.semua_tanggal))
                    }
                }
            }

            // Filter gender terapis
            FilterPilihan(
                pilihan = listOf(
                    "" to stringResource(R.string.semua),
                    GenderTerapis.LAKI_LAKI to stringResource(R.string.gender_laki),
                    GenderTerapis.PEREMPUAN to stringResource(R.string.gender_perempuan)
                ),
                dipilih = viewModel.filterGender,
                onPilih = viewModel::updateFilterGender
            )

            when (val status = viewModel.listJadwal) {
                is StatusUiJadwal.Loading -> LoadingScreen()

                is StatusUiJadwal.Error -> ErrorScreen(
                    retryAction = viewModel::loadJadwal,
                    modifier = Modifier.fillMaxSize()
                )

                is StatusUiJadwal.Success -> if (status.jadwal.isEmpty()) {
                    TeksDataKosong()
                } else {
                    LazyColumn {
                        items(items = status.jadwal, key = { it.id }) { jadwal ->
                            ItemJadwal(
                                jadwal = jadwal,
                                modifier = Modifier
                                    .padding(vertical = dimensionResource(id = R.dimen.padding_small))
                                    .clickable { navigateToFormPesanan(viewModel.idLayanan, jadwal.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Card satu jadwal: jam, tanggal, nama dan gender terapis (dipakai juga di Kelola Jadwal)
@Composable
fun ItemJadwal(
    jadwal: DataJadwal,
    modifier: Modifier = Modifier,
    keterangan: @Composable () -> Unit = {}
) {
    KartuDaftar(modifier = modifier) {
        Row(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            // Lencana jam sesi
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Text(
                    text = jadwal.jam,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_extra_small))
            ) {
                Text(
                    text = formatTanggal(jadwal.tanggal),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.format_terapis, jadwal.namaTerapis, labelGender(jadwal.gender)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                keterangan()
            }
        }
    }
}
