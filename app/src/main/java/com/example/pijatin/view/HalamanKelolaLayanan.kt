package com.example.pijatin.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.uicontroller.route.DestinasiDetailLayananAdmin
import com.example.pijatin.uicontroller.route.DestinasiEditLayanan
import com.example.pijatin.uicontroller.route.DestinasiEntryLayanan
import com.example.pijatin.uicontroller.route.DestinasiKelolaLayanan
import com.example.pijatin.viewmodel.BatasInput
import com.example.pijatin.viewmodel.BerandaViewModel
import com.example.pijatin.viewmodel.DetailLayanan
import com.example.pijatin.viewmodel.DetailLayananViewModel
import com.example.pijatin.viewmodel.EditLayananViewModel
import com.example.pijatin.viewmodel.EntryLayananViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.StatusUIDetailLayanan
import com.example.pijatin.viewmodel.UIStateLayanan
import com.example.pijatin.viewmodel.tampilJika
import kotlinx.coroutines.launch

// Kelola Layanan: daftar dan pencarian layanan memakai BerandaViewModel (REQ-14, REQ-17)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaLayananScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiKelolaLayanan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        // Tombol tambah layanan
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.entry_layanan))
            }
        }
    ) { innerPadding ->
        BodyLayanan(
            statusUiLayanan = viewModel.listLayanan,
            kataCari = viewModel.kataCari,
            onKataCariChange = viewModel::updateKataCari,
            onLayananClick = navigateToItemDetail,
            retryAction = viewModel::loadLayanan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

// Halaman tambah layanan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryLayananScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryLayananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiEntryLayanan.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryLayananBody(
            uiStateLayanan = viewModel.uiStateLayanan,
            statusSimpan = viewModel.statusSimpan,
            onLayananValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    // Kembali ke daftar hanya jika berhasil, pesan gagal dari server tetap tampil
                    if (viewModel.saveLayanan()) navigateBack()
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Halaman ubah layanan (memakai form yang sama dengan halaman tambah)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLayananScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditLayananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiEditLayanan.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryLayananBody(
            uiStateLayanan = viewModel.uiStateLayanan,
            statusSimpan = viewModel.statusSimpan,
            onLayananValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    // Contoh pesan gagal: tarif tidak dapat diubah karena masih ada pesanan aktif
                    if (viewModel.editSatuLayanan()) navigateBack()
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi halaman form layanan
@Composable
fun EntryLayananBody(
    uiStateLayanan: UIStateLayanan,
    statusSimpan: StatusSimpan,
    onLayananValueChange: (DetailLayanan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        FormLayanan(
            uiStateLayanan = uiStateLayanan,
            onValueChange = onLayananValueChange,
            enabled = statusSimpan !is StatusSimpan.Loading,
            modifier = Modifier.fillMaxWidth()
        )

        PesanGagal(statusSimpan = statusSimpan)

        TombolProses(
            teksRes = R.string.btn_simpan,
            onClick = onSaveClick,
            enabled = uiStateLayanan.isEntryValid,
            sedangProses = statusSimpan is StatusSimpan.Loading
        )
    }
}

// Form input layanan: nama, deskripsi, durasi, dan tarif
@Composable
fun FormLayanan(
    uiStateLayanan: UIStateLayanan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailLayanan) -> Unit = {},
    enabled: Boolean = true
) {
    val detail = uiStateLayanan.detailLayanan

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        var namaDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatNamaTampil = uiStateLayanan.galatNama.tampilJika(detail.namaLayanan, namaDisentuh)
        // Nama layanan: hanya huruf dan spasi, 3-100 karakter
        OutlinedTextField(
            value = detail.namaLayanan,
            onValueChange = { namaDisentuh = true; onValueChange(detail.copy(namaLayanan = it.take(BatasInput.NAMA_MAKS))) },
            label = { Text(stringResource(R.string.field_nama_layanan)) },
            isError = galatNamaTampil != null,
            supportingText = if (galatNamaTampil != null) {
                { Text(teksValidasi(galatNamaTampil)) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        var deskripsiDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatDeskripsiTampil = uiStateLayanan.galatDeskripsi.tampilJika(detail.deskripsi, deskripsiDisentuh)
        // Deskripsi: 10-500 karakter
        OutlinedTextField(
            value = detail.deskripsi,
            onValueChange = { deskripsiDisentuh = true; onValueChange(detail.copy(deskripsi = it.take(BatasInput.DESKRIPSI_MAKS))) },
            label = { Text(stringResource(R.string.field_deskripsi)) },
            isError = galatDeskripsiTampil != null,
            supportingText = if (galatDeskripsiTampil != null) {
                { Text(teksValidasi(galatDeskripsiTampil)) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            minLines = 3
        )

        var durasiDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatDurasiTampil = uiStateLayanan.galatDurasi.tampilJika(detail.durasiMenit, durasiDisentuh)
        // Durasi: hanya angka, 1-90 menit
        OutlinedTextField(
            value = detail.durasiMenit,
            onValueChange = { durasiDisentuh = true; onValueChange(detail.copy(durasiMenit = it.filter { c -> c.isDigit() }.take(MAKS_DIGIT_DURASI))) },
            label = { Text(stringResource(R.string.field_durasi)) },
            isError = galatDurasiTampil != null,
            supportingText = if (galatDurasiTampil != null) {
                { Text(teksValidasi(galatDurasiTampil)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        var tarifDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatTarifTampil = uiStateLayanan.galatTarif.tampilJika(detail.tarif, tarifDisentuh)
        // Tarif: hanya angka, 1 sampai 10.000.000
        OutlinedTextField(
            value = detail.tarif,
            onValueChange = { tarifDisentuh = true; onValueChange(detail.copy(tarif = it.filter { c -> c.isDigit() }.take(MAKS_DIGIT_TARIF))) },
            label = { Text(stringResource(R.string.field_tarif)) },
            isError = galatTarifTampil != null,
            supportingText = if (galatTarifTampil != null) {
                { Text(teksValidasi(galatTarifTampil)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Text(
            text = stringResource(R.string.required_field),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

// Batas jumlah digit input angka (cukup untuk 90 menit dan 10.000.000)
private const val MAKS_DIGIT_DURASI = 3
private const val MAKS_DIGIT_TARIF = 9

// Detail layanan Admin: tombol Ubah dan Hapus (REQ-15, REQ-16)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailLayananAdminScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailLayananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiDetailLayananAdmin.titleRes),
                canNavigateBack = true,
                navigateUp = navigateUp
            )
        },
        // Tombol edit
        floatingActionButton = {
            val uiState = viewModel.statusUIDetail
            if (uiState is StatusUIDetailLayanan.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(uiState.satuLayanan.id) },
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
                is StatusUIDetailLayanan.Loading -> LoadingScreen()

                is StatusUIDetailLayanan.Error -> ErrorScreen(retryAction = viewModel::getSatuLayanan)

                is StatusUIDetailLayanan.Success -> {
                    DetailDataLayanan(layanan = status.satuLayanan, modifier = Modifier.fillMaxWidth())

                    // Pesan gagal hapus, contoh: layanan sudah dipakai pesanan
                    PesanGagal(statusSimpan = viewModel.statusHapus)

                    TombolHapus(
                        sedangProses = viewModel.statusHapus is StatusSimpan.Loading,
                        onClick = { deleteConfirmationRequired = true }
                    )
                }
            }
        }
    }

    // Dialog konfirmasi hapus
    if (deleteConfirmationRequired) {
        DeleteConfirmationDialog(
            pesanRes = R.string.tanya_hapus_layanan,
            onDeleteConfirm = {
                deleteConfirmationRequired = false
                coroutineScope.launch {
                    if (viewModel.hapusSatuLayanan()) navigateBack()
                }
            },
            onDeleteCancel = { deleteConfirmationRequired = false }
        )
    }
}

// Tombol hapus berwarna merah (dipakai di semua detail Admin)
@Composable
fun TombolHapus(
    sedangProses: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !sedangProses,
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        border = BorderStroke(dimensionResource(id = R.dimen.divider_tebal), MaterialTheme.colorScheme.error),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(id = R.dimen.tinggi_tombol))
    ) {
        Text(stringResource(R.string.delete))
    }
}
