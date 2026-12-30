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
import com.example.pijatin.uicontroller.route.DestinasiLogin
import com.example.pijatin.viewmodel.BatasInput
import com.example.pijatin.viewmodel.DetailLogin
import com.example.pijatin.viewmodel.LoginViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.UIStateLogin
import com.example.pijatin.viewmodel.tampilJika
import kotlinx.coroutines.launch

// Halaman login Admin dan Pelanggan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navigateToBeranda: (String) -> Unit,
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiLogin.titleRes),
                canNavigateBack = false
            )
        }
    ) { innerPadding ->
        LoginBody(
            uiStateLogin = viewModel.uiStateLogin,
            statusLogin = viewModel.statusLogin,
            onLoginValueChange = viewModel::updateUiState,
            onLoginClick = {
                coroutineScope.launch {
                    // Pindah halaman hanya jika login berhasil, tujuan sesuai peran
                    if (viewModel.login()) {
                        navigateToBeranda(viewModel.peranLogin)
                    }
                }
            },
            onRegisterClick = navigateToRegister,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi halaman login
@Composable
fun LoginBody(
    uiStateLogin: UIStateLogin,
    statusLogin: StatusSimpan,
    onLoginValueChange: (DetailLogin) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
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
            text = stringResource(R.string.deskripsi_login),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        // Form email dan password
        FormLogin(
            uiStateLogin = uiStateLogin,
            onValueChange = onLoginValueChange,
            enabled = statusLogin !is StatusSimpan.Loading,
            modifier = Modifier.fillMaxWidth()
        )

        // Pesan error jika login gagal, contoh: "Email atau password salah"
        PesanGagal(statusSimpan = statusLogin)

        // Tombol masuk dengan indikator loading
        TombolProses(
            teksRes = R.string.btn_login,
            onClick = onLoginClick,
            enabled = uiStateLogin.isEntryValid,
            sedangProses = statusLogin is StatusSimpan.Loading
        )

        // Pindah ke halaman registrasi
        TextButton(onClick = onRegisterClick) {
            Text(stringResource(R.string.belum_punya_akun))
        }
    }
}

// Form input login
@Composable
fun FormLogin(
    uiStateLogin: UIStateLogin,
    modifier: Modifier = Modifier,
    onValueChange: (DetailLogin) -> Unit = {},
    enabled: Boolean = true
) {
    val detailLogin = uiStateLogin.detailLogin

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        var emailDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatEmailTampil = uiStateLogin.galatEmail.tampilJika(detailLogin.email, emailDisentuh)
        // Input email, maksimal 100 karakter dan harus berformat email
        OutlinedTextField(
            value = detailLogin.email,
            onValueChange = { emailDisentuh = true; onValueChange(detailLogin.copy(email = it.take(BatasInput.EMAIL_MAKS))) },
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
        val galatPasswordTampil = uiStateLogin.galatPassword.tampilJika(detailLogin.password, passwordDisentuh)
        // Input password, spasi tidak diterima
        OutlinedTextField(
            value = detailLogin.password,
            onValueChange = {
                passwordDisentuh = true
                onValueChange(detailLogin.copy(password = it.filterNot { c -> c.isWhitespace() }.take(BatasInput.PASSWORD_MAKS)))
            },
            label = { Text(stringResource(R.string.password)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            isError = galatPasswordTampil != null,
            supportingText = if (galatPasswordTampil != null) {
                { Text(teksValidasi(galatPasswordTampil)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
    }
}
