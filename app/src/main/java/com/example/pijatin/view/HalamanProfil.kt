package com.example.pijatin.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.uicontroller.route.DestinasiProfil
import com.example.pijatin.viewmodel.KeluarViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.ProfilViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.StatusUiProfil
import kotlinx.coroutines.launch

// Profil Pelanggan: ubah data diri, Simpan, dan Keluar (REQ-11, REQ-59)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {},
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory),
    keluarViewModel: KeluarViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var konfirmasiKeluar by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiProfil.titleRes),
                canNavigateBack = false
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val status = viewModel.statusProfil) {
                is StatusUiProfil.Loading -> LoadingScreen()

                is StatusUiProfil.Error -> ErrorScreen(retryAction = viewModel::loadProfil)

                is StatusUiProfil.Success -> {
                    // Email hanya ditampilkan, tidak dapat diubah
                    OutlinedTextField(
                        value = status.email,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text(stringResource(R.string.label_email)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    FormDataDiri(
                        uiState = viewModel.uiStateDataDiri,
                        onValueChange = viewModel::updateUiState,
                        enabled = viewModel.statusSimpan !is StatusSimpan.Loading,
                        modifier = Modifier.fillMaxWidth()
                    )

                    PesanGagal(statusSimpan = viewModel.statusSimpan)
                    if (viewModel.statusSimpan is StatusSimpan.Success) {
                        Text(
                            text = stringResource(R.string.profil_berhasil_disimpan),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    TombolProses(
                        teksRes = R.string.btn_simpan,
                        onClick = { coroutineScope.launch { viewModel.simpanProfil() } },
                        enabled = viewModel.uiStateDataDiri.isEntryValid,
                        sedangProses = viewModel.statusSimpan is StatusSimpan.Loading
                    )
                }
            }

            // Tombol Keluar tetap tersedia walaupun profil gagal dimuat
            TombolKeluar(
                sedangKeluar = keluarViewModel.sedangKeluar,
                onClick = { konfirmasiKeluar = true }
            )
        }
    }

    // Dialog konfirmasi sebelum keluar; setelah sesi dihapus PijatInApp membuka Login
    if (konfirmasiKeluar) {
        DeleteConfirmationDialog(
            pesanRes = R.string.tanya_keluar,
            onDeleteConfirm = {
                konfirmasiKeluar = false
                coroutineScope.launch { keluarViewModel.keluar() }
            },
            onDeleteCancel = { konfirmasiKeluar = false }
        )
    }
}
