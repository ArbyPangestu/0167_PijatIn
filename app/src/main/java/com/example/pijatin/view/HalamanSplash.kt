package com.example.pijatin.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.SplashViewModel
import com.example.pijatin.viewmodel.StatusSplash

// Halaman pembuka yang memeriksa sesi login (REQ-7)
@Composable
fun SplashScreen(
    navigateToLogin: () -> Unit,
    navigateToDashboardAdmin: () -> Unit,
    navigateToBerandaPelanggan: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // Pindah halaman setelah pemeriksaan sesi selesai
    LaunchedEffect(viewModel.statusSplash) {
        when (viewModel.statusSplash) {
            StatusSplash.KeLogin -> navigateToLogin()
            StatusSplash.KeDashboardAdmin -> navigateToDashboardAdmin()
            StatusSplash.KeBerandaPelanggan -> navigateToBerandaPelanggan()
            StatusSplash.Memeriksa -> {}
        }
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_extra_large)),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(id = R.dimen.padding_medium),
                Alignment.CenterVertically
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo dan nama aplikasi
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(dimensionResource(id = R.dimen.logo_size))
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            // Indikator selama sesi diperiksa
            CircularProgressIndicator()
            Text(
                text = stringResource(R.string.memeriksa_sesi),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
