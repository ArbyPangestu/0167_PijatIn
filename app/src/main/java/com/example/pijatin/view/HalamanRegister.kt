package com.example.pijatin.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.uicontroller.route.DestinasiRegister
import com.example.pijatin.viewmodel.BatasInput
import com.example.pijatin.viewmodel.DetailRegister
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.RegisterViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.UIStateRegister
import com.example.pijatin.viewmodel.tampilJika
import kotlinx.coroutines.launch

// Halaman registrasi akun Pelanggan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        RegisterBody(
            uiStateRegister = viewModel.uiStateRegister,
            statusRegister = viewModel.statusRegister,
            onRegisterValueChange = viewModel::updateUiState,
            onRegisterClick = {
                coroutineScope.launch {
                    // Kembali ke Login hanya jika registrasi berhasil
                    if (viewModel.register()) {
                        navigateBack()
                    }
                }
            },
            onLoginClick = navigateBack,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi halaman registrasi
@Composable
fun RegisterBody(
    uiStateRegister: UIStateRegister,
    statusRegister: StatusSimpan,
    onRegisterValueChange: (DetailRegister) -> Unit,
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_extra_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo dan nama aplikasi
        LogoBulat(modifier = Modifier.size(dimensionResource(id = R.dimen.logo_size)))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Deskripsi
        Text(
            text = stringResource(R.string.deskripsi_register),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        // Form email dan password
        FormRegister(
            uiStateRegister = uiStateRegister,
            onValueChange = onRegisterValueChange,
            enabled = statusRegister !is StatusSimpan.Loading,
            modifier = Modifier.fillMaxWidth()
        )

        // Pesan error dari server, contoh: "Email sudah terdaftar"
        PesanGagal(statusSimpan = statusRegister)

        // Tombol daftar dengan indikator loading
        TombolProses(
            teksRes = R.string.btn_register,
            onClick = onRegisterClick,
            enabled = uiStateRegister.isEntryValid,
            sedangProses = statusRegister is StatusSimpan.Loading
        )

        // Kembali ke halaman login
        TextButton(onClick = onLoginClick) {
            Text(stringResource(R.string.sudah_punya_akun))
        }
    }
}

// Form input registrasi
@Composable
fun FormRegister(
    uiStateRegister: UIStateRegister,
    modifier: Modifier = Modifier,
    onValueChange: (DetailRegister) -> Unit = {},
    enabled: Boolean = true
) {
    val detailRegister = uiStateRegister.detailRegister

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        var emailDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatEmailTampil = uiStateRegister.galatEmail.tampilJika(detailRegister.email, emailDisentuh)
        // Input email, maksimal 100 karakter dan harus berformat email
        OutlinedTextField(
            value = detailRegister.email,
            onValueChange = { emailDisentuh = true; onValueChange(detailRegister.copy(email = it.take(BatasInput.EMAIL_MAKS))) },
            label = { Text(stringResource(R.string.email)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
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
        val galatPasswordTampil = uiStateRegister.galatPassword.tampilJika(detailRegister.password, passwordDisentuh)
        // Input password: 8-64 karakter, huruf dan angka, tanpa spasi
        OutlinedTextField(
            value = detailRegister.password,
            onValueChange = {
                passwordDisentuh = true
                onValueChange(detailRegister.copy(password = it.filterNot { c -> c.isWhitespace() }.take(BatasInput.PASSWORD_MAKS)))
            },
            label = { Text(stringResource(R.string.password)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            isError = galatPasswordTampil != null,
            supportingText = { TeksBantuanInput(galatPasswordTampil, R.string.petunjuk_password) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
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
