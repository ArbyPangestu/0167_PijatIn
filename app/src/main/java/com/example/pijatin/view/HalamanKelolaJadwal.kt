package com.example.pijatin.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.pijatin.modeldata.JamSesi
import com.example.pijatin.modeldata.StatusJadwal
import com.example.pijatin.uicontroller.route.DestinasiDetailJadwal
import com.example.pijatin.uicontroller.route.DestinasiEditJadwal
import com.example.pijatin.uicontroller.route.DestinasiEntryJadwal
import com.example.pijatin.uicontroller.route.DestinasiKelolaJadwal
import com.example.pijatin.viewmodel.DetailJadwal
import com.example.pijatin.viewmodel.DetailJadwalViewModel
import com.example.pijatin.viewmodel.EditJadwalViewModel
import com.example.pijatin.viewmodel.EntryJadwalViewModel
import com.example.pijatin.viewmodel.KelolaJadwalViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.StatusUIDetailJadwal
import com.example.pijatin.viewmodel.StatusUiJadwal
import com.example.pijatin.viewmodel.UIStateJadwal
import kotlinx.coroutines.launch

// Teks status jadwal untuk ditampilkan
@Composable
fun labelStatusJadwal(status: String): String = when (status) {
    StatusJadwal.TERSEDIA -> stringResource(R.string.status_tersedia)
    StatusJadwal.DIPESAN -> stringResource(R.string.status_dipesan)
    else -> status
}

// Kelola Jadwal: filter tanggal, gender, dan status (REQ-29, REQ-32)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaJadwalScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KelolaJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiKelolaJadwal.titleRes),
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
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.entry_jadwal))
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
            FilterTanggal(
                tanggal = viewModel.filterTanggal,
                onTanggalChange = viewModel::updateFilterTanggal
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
                        StatusJadwal.pilihanStatus.map { it to labelStatusJadwal(it) },
                dipilih = viewModel.filterStatus,
                onPilih = viewModel::updateFilterStatus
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
                    LazyColumn(contentPadding = PaddingValues(bottom = dimensionResource(id = R.dimen.ruang_fab))) {
                        items(items = status.jadwal, key = { it.id }) { jadwal ->
                            ItemJadwal(
                                jadwal = jadwal,
                                modifier = Modifier
                                    .padding(vertical = dimensionResource(id = R.dimen.padding_small))
                                    .clickable { navigateToItemDetail(jadwal.id) },
                                keterangan = { TeksStatusJadwal(jadwal.status) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Label status jadwal: tersedia hijau, dipesan merah
@Composable
fun TeksStatusJadwal(status: String) {
    LabelStatus(
        teks = labelStatusJadwal(status),
        warna = if (status == StatusJadwal.TERSEDIA) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    )
}

// Filter tanggal dengan tombol untuk mengosongkan (semua tanggal)
@Composable
fun FilterTanggal(
    tanggal: String,
    onTanggalChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        TanggalField(
            value = tanggal,
            onDateSelected = onTanggalChange,
            labelRes = R.string.filter_tanggal,
            modifier = Modifier.weight(1f)
        )
        if (tanggal.isNotBlank()) {
            TextButton(onClick = { onTanggalChange("") }) {
                Text(stringResource(R.string.semua_tanggal))
            }
        }
    }
}

// Halaman tambah jadwal
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryJadwalScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiEntryJadwal.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryJadwalBody(
            uiStateJadwal = viewModel.uiStateJadwal,
            daftarTerapis = viewModel.daftarTerapis,
            statusSimpan = viewModel.statusSimpan,
            onJadwalValueChange = viewModel::updateUiState,
            onSaveClick = { coroutineScope.launch { if (viewModel.saveJadwal()) navigateBack() } },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Halaman ubah jadwal
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditJadwalScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiEditJadwal.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryJadwalBody(
            uiStateJadwal = viewModel.uiStateJadwal,
            daftarTerapis = viewModel.daftarTerapis,
            statusSimpan = viewModel.statusSimpan,
            onJadwalValueChange = viewModel::updateUiState,
            onSaveClick = { coroutineScope.launch { if (viewModel.editSatuJadwal()) navigateBack() } },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi form jadwal: terapis aktif, tanggal (hari ini dan setelahnya), dan jam sesi
@Composable
fun EntryJadwalBody(
    uiStateJadwal: UIStateJadwal,
    daftarTerapis: List<DataTerapis>,
    statusSimpan: StatusSimpan,
    onJadwalValueChange: (DetailJadwal) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStateJadwal.detailJadwal
    val enabled = statusSimpan !is StatusSimpan.Loading

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        // Pilihan terapis aktif (REQ-25)
        Text(text = stringResource(R.string.field_terapis))
        if (daftarTerapis.isEmpty()) {
            Text(
                text = stringResource(R.string.terapis_aktif_kosong),
                color = MaterialTheme.colorScheme.error
            )
        } else {
            FilterPilihan(
                pilihan = daftarTerapis.map { it.id.toString() to stringResource(R.string.format_terapis, it.nama, labelGender(it.gender)) },
                dipilih = if (detail.therapistId > 0) detail.therapistId.toString() else "",
                onPilih = { if (enabled) onJadwalValueChange(detail.copy(therapistId = it.toIntOrNull() ?: 0)) }
            )
        }

        // Tanggal: tanggal yang sudah lewat tidak dapat dipilih (REQ-28)
        TanggalField(
            value = detail.tanggal,
            onDateSelected = { onJadwalValueChange(detail.copy(tanggal = it)) },
            labelRes = R.string.field_tanggal,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        // Jam sesi tetap
        Text(text = stringResource(R.string.field_jam))
        FilterPilihan(
            pilihan = JamSesi.pilihanJam.map { it to it },
            dipilih = detail.jam,
            onPilih = { if (enabled) onJadwalValueChange(detail.copy(jam = it)) }
        )

        Text(text = stringResource(R.string.required_field), style = MaterialTheme.typography.bodySmall)

        // Pesan dari server, contoh: jadwal sudah lewat atau terapis sudah memiliki jadwal di jam itu
        PesanGagal(statusSimpan = statusSimpan)

        TombolProses(
            teksRes = R.string.btn_simpan,
            onClick = onSaveClick,
            enabled = uiStateJadwal.isEntryValid,
            sedangProses = statusSimpan is StatusSimpan.Loading
        )
    }
}

// Detail jadwal Admin: Ubah dan Hapus hanya untuk jadwal tersedia (REQ-30, REQ-31)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailJadwalScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiDetailJadwal.titleRes),
                canNavigateBack = true,
                navigateUp = navigateUp
            )
        },
        floatingActionButton = {
            val uiState = viewModel.statusUIDetail
            if (uiState is StatusUIDetailJadwal.Success && uiState.satuJadwal.status == StatusJadwal.TERSEDIA) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(uiState.satuJadwal.id) },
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
                is StatusUIDetailJadwal.Loading -> LoadingScreen()

                is StatusUIDetailJadwal.Error -> ErrorScreen(retryAction = viewModel::getSatuJadwal)

                is StatusUIDetailJadwal.Success -> {
                    val jadwal = status.satuJadwal
                    KartuDetail(modifier = Modifier.fillMaxWidth()) {
                        BarisDetailData(
                            labelResID = R.string.label_detail_terapis,
                            itemDetail = stringResource(R.string.format_terapis, jadwal.namaTerapis, labelGender(jadwal.gender))
                        )
                        BarisDetailData(labelResID = R.string.label_detail_tanggal, itemDetail = formatTanggal(jadwal.tanggal))
                        BarisDetailData(labelResID = R.string.label_detail_jam, itemDetail = jadwal.jam)
                        BarisDetailData(labelResID = R.string.label_detail_status, itemDetail = labelStatusJadwal(jadwal.status))
                    }

                    if (jadwal.status == StatusJadwal.TERSEDIA) {
                        // Pesan gagal hapus, contoh: jadwal pernah dipakai pesanan
                        PesanGagal(statusSimpan = viewModel.statusHapus)

                        TombolHapus(
                            sedangProses = viewModel.statusHapus is StatusSimpan.Loading,
                            onClick = { deleteConfirmationRequired = true }
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.keterangan_jadwal_dipesan),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }

    if (deleteConfirmationRequired) {
        DeleteConfirmationDialog(
            pesanRes = R.string.tanya_hapus_jadwal,
            onDeleteConfirm = {
                deleteConfirmationRequired = false
                coroutineScope.launch { if (viewModel.hapusSatuJadwal()) navigateBack() }
            },
            onDeleteCancel = { deleteConfirmationRequired = false }
        )
    }
}
