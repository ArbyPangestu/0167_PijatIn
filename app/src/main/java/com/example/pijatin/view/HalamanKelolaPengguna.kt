package com.example.pijatin.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataPengguna
import com.example.pijatin.modeldata.PeranPengguna
import com.example.pijatin.uicontroller.route.DestinasiDetailPengguna
import com.example.pijatin.uicontroller.route.DestinasiEditPengguna
import com.example.pijatin.uicontroller.route.DestinasiEntryPengguna
import com.example.pijatin.uicontroller.route.DestinasiKelolaPengguna
import com.example.pijatin.viewmodel.BatasInput
import com.example.pijatin.viewmodel.DetailPengguna
import com.example.pijatin.viewmodel.DetailPenggunaViewModel
import com.example.pijatin.viewmodel.EditPenggunaViewModel
import com.example.pijatin.viewmodel.EntryPenggunaViewModel
import com.example.pijatin.viewmodel.KelolaPenggunaViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.StatusUIDetailPengguna
import com.example.pijatin.viewmodel.StatusUiPengguna
import com.example.pijatin.viewmodel.UIStatePengguna
import com.example.pijatin.viewmodel.tampilJika
import kotlinx.coroutines.launch

// Teks peran untuk ditampilkan
@Composable
fun labelPeran(peran: String): String = when (peran) {
    PeranPengguna.ADMIN -> stringResource(R.string.peran_admin)
    PeranPengguna.PELANGGAN -> stringResource(R.string.peran_pelanggan)
    else -> peran
}

// Kelola Pengguna: cari nama atau email, filter peran (REQ-55, REQ-58)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaPenggunaScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KelolaPenggunaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiKelolaPengguna.titleRes),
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
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.entry_pengguna))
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
                labelRes = R.string.cari_pengguna,
                modifier = Modifier.padding(top = dimensionResource(id = R.dimen.padding_small))
            )

            FilterPilihan(
                pilihan = listOf("" to stringResource(R.string.semua_peran)) +
                        PeranPengguna.pilihanPeran.map { it to labelPeran(it) },
                dipilih = viewModel.filterPeran,
                onPilih = viewModel::updateFilterPeran
            )

            when (val status = viewModel.listPengguna) {
                is StatusUiPengguna.Loading -> LoadingScreen()

                is StatusUiPengguna.Error -> ErrorScreen(
                    retryAction = viewModel::loadPengguna,
                    modifier = Modifier.fillMaxSize()
                )

                is StatusUiPengguna.Success -> if (status.pengguna.isEmpty()) {
                    TeksDataKosong()
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = dimensionResource(id = R.dimen.ruang_fab))) {
                        items(items = status.pengguna, key = { it.id }) { pengguna ->
                            ItemPengguna(
                                pengguna = pengguna,
                                modifier = Modifier
                                    .padding(vertical = dimensionResource(id = R.dimen.padding_small))
                                    .clickable { navigateToItemDetail(pengguna.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Card satu pengguna: nama, email, dan peran
@Composable
fun ItemPengguna(pengguna: DataPengguna, modifier: Modifier = Modifier) {
    KartuDaftar(modifier = modifier) {
        Row(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(dimensionResource(id = R.dimen.ikon_bulat_size))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pengguna.nama ?: stringResource(R.string.tanpa_data),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = pengguna.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LabelStatus(
                teks = labelPeran(pengguna.role),
                warna = if (pengguna.role == PeranPengguna.ADMIN) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }
    }
}

// Halaman tambah akun (Admin atau Pelanggan)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryPenggunaScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryPenggunaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiEntryPengguna.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            FormTambahPengguna(
                uiStatePengguna = viewModel.uiStatePengguna,
                onValueChange = viewModel::updateUiState,
                enabled = viewModel.statusSimpan !is StatusSimpan.Loading,
                modifier = Modifier.fillMaxWidth()
            )

            // Pesan dari server, contoh: "Email sudah terdaftar"
            PesanGagal(statusSimpan = viewModel.statusSimpan)

            TombolProses(
                teksRes = R.string.btn_simpan,
                onClick = { coroutineScope.launch { if (viewModel.savePengguna()) navigateBack() } },
                enabled = viewModel.uiStatePengguna.isEntryValid,
                sedangProses = viewModel.statusSimpan is StatusSimpan.Loading
            )
        }
    }
}

// Form tambah akun: email, password, peran, dan nama
@Composable
fun FormTambahPengguna(
    uiStatePengguna: UIStatePengguna,
    onValueChange: (DetailPengguna) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val detail = uiStatePengguna.detailPengguna

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        var emailDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatEmailTampil = uiStatePengguna.galatEmail.tampilJika(detail.email, emailDisentuh)
        OutlinedTextField(
            value = detail.email,
            onValueChange = { emailDisentuh = true; onValueChange(detail.copy(email = it.take(BatasInput.EMAIL_MAKS))) },
            label = { Text(stringResource(R.string.email)) },
            isError = galatEmailTampil != null,
            supportingText = if (galatEmailTampil != null) {
                { Text(teksValidasi(galatEmailTampil)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        var passwordDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatPasswordTampil = uiStatePengguna.galatPassword.tampilJika(detail.password, passwordDisentuh)
        OutlinedTextField(
            value = detail.password,
            onValueChange = {
                passwordDisentuh = true
                onValueChange(detail.copy(password = it.filterNot { c -> c.isWhitespace() }.take(BatasInput.PASSWORD_MAKS)))
            },
            label = { Text(stringResource(R.string.password)) },
            visualTransformation = PasswordVisualTransformation(),
            isError = galatPasswordTampil != null,
            supportingText = { TeksBantuanInput(galatPasswordTampil, R.string.petunjuk_password) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        var namaDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatNamaTampil = uiStatePengguna.galatNama.tampilJika(detail.nama, namaDisentuh)
        OutlinedTextField(
            value = detail.nama,
            onValueChange = { namaDisentuh = true; onValueChange(detail.copy(nama = it.take(BatasInput.NAMA_MAKS))) },
            label = { Text(stringResource(R.string.field_nama)) },
            isError = galatNamaTampil != null,
            supportingText = if (galatNamaTampil != null) {
                { Text(teksValidasi(galatNamaTampil)) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        PilihanRadio(
            judulRes = R.string.field_peran,
            pilihan = PeranPengguna.pilihanPeran.map { it to labelPeran(it) },
            dipilih = detail.role,
            onPilih = { onValueChange(detail.copy(role = it)) },
            enabled = enabled
        )

        Text(text = stringResource(R.string.required_field), style = MaterialTheme.typography.bodySmall)
    }
}

// Halaman ubah data diri akun: nama wajib, data lain opsional tetapi dicek jika diisi (REQ-56)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPenggunaScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditPenggunaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiEditPengguna.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            FormDataDiri(
                uiState = viewModel.uiStateDataDiri,
                onValueChange = viewModel::updateUiState,
                enabled = viewModel.statusSimpan !is StatusSimpan.Loading,
                wajibLengkap = false,
                modifier = Modifier.fillMaxWidth()
            )

            PesanGagal(statusSimpan = viewModel.statusSimpan)

            TombolProses(
                teksRes = R.string.btn_simpan,
                onClick = { coroutineScope.launch { if (viewModel.editSatuPengguna()) navigateBack() } },
                enabled = viewModel.uiStateDataDiri.isEntryValid,
                sedangProses = viewModel.statusSimpan is StatusSimpan.Loading
            )
        }
    }
}

// Detail pengguna Admin: tombol Ubah dan Hapus (REQ-57)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPenggunaScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailPenggunaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiDetailPengguna.titleRes),
                canNavigateBack = true,
                navigateUp = navigateUp
            )
        },
        floatingActionButton = {
            val uiState = viewModel.statusUIDetail
            if (uiState is StatusUIDetailPengguna.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(uiState.satuPengguna.id) },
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
                is StatusUIDetailPengguna.Loading -> LoadingScreen()

                is StatusUIDetailPengguna.Error -> ErrorScreen(retryAction = viewModel::getSatuPengguna)

                is StatusUIDetailPengguna.Success -> {
                    val pengguna = status.satuPengguna
                    val kosong = stringResource(R.string.tanpa_data)
                    KartuDetail(modifier = Modifier.fillMaxWidth()) {
                        BarisDetailData(labelResID = R.string.label_detail_nama, itemDetail = pengguna.nama ?: kosong)
                        BarisDetailData(labelResID = R.string.label_detail_email, itemDetail = pengguna.email)
                        BarisDetailData(labelResID = R.string.label_detail_peran, itemDetail = labelPeran(pengguna.role))
                        BarisDetailData(labelResID = R.string.label_detail_whatsapp, itemDetail = pengguna.noWhatsapp ?: kosong)
                        BarisDetailPanjang(labelResID = R.string.label_detail_alamat, itemDetail = pengguna.alamat ?: kosong)
                        BarisTautanMaps(link = pengguna.linkMaps)
                    }

                    // Pesan gagal hapus, contoh: akun sendiri atau masih memiliki pesanan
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
            pesanRes = R.string.tanya_hapus_pengguna,
            onDeleteConfirm = {
                deleteConfirmationRequired = false
                coroutineScope.launch { if (viewModel.hapusSatuPengguna()) navigateBack() }
            },
            onDeleteCancel = { deleteConfirmationRequired = false }
        )
    }
}
