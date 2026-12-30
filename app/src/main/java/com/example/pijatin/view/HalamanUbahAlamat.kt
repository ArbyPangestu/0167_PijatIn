package com.example.pijatin.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.uicontroller.route.DestinasiUbahAlamat
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.UbahAlamatViewModel
import kotlinx.coroutines.launch

// Ubah alamat dan tautan Google Maps pesanan menunggu (REQ-44)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UbahAlamatScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UbahAlamatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiUbahAlamat.titleRes),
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
                hanyaAlamat = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Pesan dari server, contoh: pesanan sudah tidak berstatus menunggu
            PesanGagal(statusSimpan = viewModel.statusSimpan)

            TombolProses(
                teksRes = R.string.btn_simpan,
                onClick = {
                    coroutineScope.launch {
                        if (viewModel.simpanAlamat()) navigateBack()
                    }
                },
                enabled = viewModel.uiStateDataDiri.isEntryValid,
                sedangProses = viewModel.statusSimpan is StatusSimpan.Loading
            )
        }
    }
}
