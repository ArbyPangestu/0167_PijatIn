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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataTerapis
import com.example.pijatin.modeldata.GenderTerapis
import com.example.pijatin.modeldata.StatusTerapis
import com.example.pijatin.uicontroller.route.DestinasiDetailTerapis
import com.example.pijatin.uicontroller.route.DestinasiEditTerapis
import com.example.pijatin.uicontroller.route.DestinasiEntryTerapis
import com.example.pijatin.uicontroller.route.DestinasiKelolaTerapis
import com.example.pijatin.viewmodel.BatasInput
import com.example.pijatin.viewmodel.DetailTerapis
import com.example.pijatin.viewmodel.DetailTerapisViewModel
import com.example.pijatin.viewmodel.EditTerapisViewModel
import com.example.pijatin.viewmodel.EntryTerapisViewModel
import com.example.pijatin.viewmodel.KelolaTerapisViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.StatusUIDetailTerapis
import com.example.pijatin.viewmodel.StatusUiTerapis
import com.example.pijatin.viewmodel.UIStateTerapis
import kotlinx.coroutines.launch

// Teks status terapis untuk ditampilkan
@Composable
fun labelStatusTerapis(status: String): String = when (status) {
    StatusTerapis.AKTIF -> stringResource(R.string.status_aktif)
    StatusTerapis.NONAKTIF -> stringResource(R.string.status_nonaktif)
    else -> status
}

// Kelola Terapis: daftar, cari nama, filter gender dan status (REQ-21, REQ-24)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaTerapisScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KelolaTerapisViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiKelolaTerapis.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.entry_terapis))
            }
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
            KolomCari(
                kataCari = viewModel.kataCari,
                onKataCariChange = viewModel::updateKataCari,
                labelRes = R.string.cari_terapis,
                modifier = Modifier.padding(top = dimensionResource(id = R.dimen.padding_small))
            )

            FilterPilihan(
                pilihan = listOf(
                    "" to stringResource(R.string.semua_gender),
                    GenderTerapis.LAKI_LAKI to stringResource(R.string.gender_laki),
                    GenderTerapis.PEREMPUAN to stringResource(R.string.gender_perempuan)
                ),
                dipilih = viewModel.filterGender,
                onPilih = viewModel::updateFilterGender
            )

            FilterPilihan(
                pilihan = listOf("" to stringResource(R.string.semua_status)) +
                        StatusTerapis.pilihanStatus.map { it to labelStatusTerapis(it) },
                dipilih = viewModel.filterStatus,
                onPilih = viewModel::updateFilterStatus
            )

            when (val status = viewModel.listTerapis) {
                is StatusUiTerapis.Loading -> LoadingScreen()

                is StatusUiTerapis.Error -> ErrorScreen(
                    retryAction = viewModel::loadTerapis,
                    modifier = Modifier.fillMaxSize()
                )

                is StatusUiTerapis.Success -> if (status.terapis.isEmpty()) {
                    TeksDataKosong()
                } else {
                    LazyColumn {
                        items(items = status.terapis, key = { it.id }) { terapis ->
                            ItemTerapis(
                                terapis = terapis,
                                modifier = Modifier
                                    .padding(vertical = dimensionResource(id = R.dimen.padding_small))
                                    .clickable { navigateToItemDetail(terapis.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Card satu terapis: nama, gender, dan status
@Composable
fun ItemTerapis(terapis: DataTerapis, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.card_elevation)
        )
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = terapis.nama, style = MaterialTheme.typography.titleLarge)
                Text(text = labelGender(terapis.gender), style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = labelStatusTerapis(terapis.status),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (terapis.status == StatusTerapis.AKTIF) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}

// Halaman tambah terapis
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryTerapisScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryTerapisViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiEntryTerapis.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryTerapisBody(
            uiStateTerapis = viewModel.uiStateTerapis,
            statusSimpan = viewModel.statusSimpan,
            onTerapisValueChange = viewModel::updateUiState,
            onSaveClick = { coroutineScope.launch { if (viewModel.saveTerapis()) navigateBack() } },
            tampilkanStatus = false,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Halaman ubah terapis, status aktif atau nonaktif dapat diubah
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTerapisScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditTerapisViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiEditTerapis.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryTerapisBody(
            uiStateTerapis = viewModel.uiStateTerapis,
            statusSimpan = viewModel.statusSimpan,
            onTerapisValueChange = viewModel::updateUiState,
            onSaveClick = { coroutineScope.launch { if (viewModel.editSatuTerapis()) navigateBack() } },
            tampilkanStatus = true,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi form terapis (dipakai halaman tambah dan ubah)
@Composable
fun EntryTerapisBody(
    uiStateTerapis: UIStateTerapis,
    statusSimpan: StatusSimpan,
    onTerapisValueChange: (DetailTerapis) -> Unit,
    onSaveClick: () -> Unit,
    tampilkanStatus: Boolean,
    modifier: Modifier = Modifier
) {
    val detail = uiStateTerapis.detailTerapis
    val enabled = statusSimpan !is StatusSimpan.Loading

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        // Nama terapis: hanya huruf dan spasi
        OutlinedTextField(
            value = detail.nama,
            onValueChange = { onTerapisValueChange(detail.copy(nama = it.take(BatasInput.NAMA_MAKS))) },
            label = { Text(stringResource(R.string.field_nama_terapis)) },
            isError = uiStateTerapis.galatNama != null,
            supportingText = if (uiStateTerapis.galatNama != null) {
                { Text(teksValidasi(uiStateTerapis.galatNama)) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        // Pilihan gender
        PilihanRadio(
            judulRes = R.string.field_gender,
            pilihan = GenderTerapis.pilihanGender.map { it to labelGender(it) },
            dipilih = detail.gender,
            onPilih = { onTerapisValueChange(detail.copy(gender = it)) },
            enabled = enabled
        )

        // Pilihan status hanya saat ubah; terapis nonaktif tidak dapat dipilih untuk jadwal baru
        if (tampilkanStatus) {
            PilihanRadio(
                judulRes = R.string.field_status,
                pilihan = StatusTerapis.pilihanStatus.map { it to labelStatusTerapis(it) },
                dipilih = detail.status,
                onPilih = { onTerapisValueChange(detail.copy(status = it)) },
                enabled = enabled
            )
        }

        Text(text = stringResource(R.string.required_field), style = MaterialTheme.typography.bodySmall)

        PesanGagal(statusSimpan = statusSimpan)

        TombolProses(
            teksRes = R.string.btn_simpan,
            onClick = onSaveClick,
            enabled = uiStateTerapis.isEntryValid,
            sedangProses = statusSimpan is StatusSimpan.Loading
        )
    }
}

// Pilihan RadioButton dengan judul (contoh: gender, status, peran)
@Composable
fun PilihanRadio(
    @StringRes judulRes: Int,
    pilihan: List<Pair<String, String>>,
    dipilih: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(modifier = modifier) {
        Text(text = stringResource(judulRes))
        Row {
            pilihan.forEach { (nilai, label) ->
                Row(
                    modifier = Modifier.selectable(
                        selected = dipilih == nilai,
                        enabled = enabled,
                        onClick = { onPilih(nilai) }
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = dipilih == nilai,
                        enabled = enabled,
                        onClick = { onPilih(nilai) }
                    )
                    Text(label)
                }
            }
        }
    }
}

// Detail terapis Admin: tombol Ubah dan Hapus (REQ-22, REQ-23)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTerapisScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailTerapisViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiDetailTerapis.titleRes),
                canNavigateBack = true,
                navigateUp = navigateUp
            )
        },
        floatingActionButton = {
            val uiState = viewModel.statusUIDetail
            if (uiState is StatusUIDetailTerapis.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(uiState.satuTerapis.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = stringResource(R.string.update))
                }
            }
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
                is StatusUIDetailTerapis.Loading -> LoadingScreen()

                is StatusUIDetailTerapis.Error -> ErrorScreen(retryAction = viewModel::getSatuTerapis)

                is StatusUIDetailTerapis.Success -> {
                    KartuDetail(modifier = Modifier.fillMaxWidth()) {
                        BarisDetailData(labelResID = R.string.label_detail_nama, itemDetail = status.satuTerapis.nama)
                        BarisDetailData(
                            labelResID = R.string.label_detail_gender,
                            itemDetail = labelGender(status.satuTerapis.gender)
                        )
                        BarisDetailData(
                            labelResID = R.string.label_detail_status,
                            itemDetail = labelStatusTerapis(status.satuTerapis.status)
                        )
                    }

                    // Pesan gagal hapus, contoh: terapis masih memiliki jadwal
                    PesanGagal(statusSimpan = viewModel.statusHapus)

                    TombolHapus(
                        sedangProses = viewModel.statusHapus is StatusSimpan.Loading,
                        onClick = { deleteConfirmationRequired = true }
                    )
                }
            }
        }
    }

    if (deleteConfirmationRequired) {
        DeleteConfirmationDialog(
            pesanRes = R.string.tanya_hapus_terapis,
            onDeleteConfirm = {
                deleteConfirmationRequired = false
                coroutineScope.launch { if (viewModel.hapusSatuTerapis()) navigateBack() }
            },
            onDeleteCancel = { deleteConfirmationRequired = false }
        )
    }
}

// Card detail berwarna primaryContainer berisi baris-baris detail
@Composable
fun KartuDetail(
    modifier: Modifier = Modifier,
    isi: @Composable () -> Unit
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
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            isi()
        }
    }
}
