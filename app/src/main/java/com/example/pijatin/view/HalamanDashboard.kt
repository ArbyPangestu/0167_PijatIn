package com.example.pijatin.view

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.uicontroller.route.DestinasiDashboard
import com.example.pijatin.viewmodel.KeluarViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

// Satu menu pengelolaan data pada Dashboard Admin
data class MenuAdmin(
    @StringRes val judulRes: Int,
    @StringRes val deskripsiRes: Int,
    val ikon: ImageVector,
    val onClick: () -> Unit
)

// Dashboard Admin: menu pengelolaan data dan tombol Keluar (REQ-9, REQ-11)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardAdminScreen(
    navigateToKelolaLayanan: () -> Unit,
    navigateToKelolaTerapis: () -> Unit,
    navigateToKelolaJadwal: () -> Unit,
    navigateToKelolaPesanan: () -> Unit,
    navigateToKelolaPengguna: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KeluarViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val daftarMenu = listOf(
        MenuAdmin(R.string.kelola_layanan, R.string.deskripsi_kelola_layanan, Icons.Default.Favorite, navigateToKelolaLayanan),
        MenuAdmin(R.string.kelola_terapis, R.string.deskripsi_kelola_terapis, Icons.Default.Face, navigateToKelolaTerapis),
        MenuAdmin(R.string.kelola_jadwal, R.string.deskripsi_kelola_jadwal, Icons.Default.DateRange, navigateToKelolaJadwal),
        MenuAdmin(R.string.kelola_pesanan, R.string.deskripsi_kelola_pesanan, Icons.AutoMirrored.Filled.List, navigateToKelolaPesanan),
        MenuAdmin(R.string.kelola_pengguna, R.string.deskripsi_kelola_pengguna, Icons.Default.AccountCircle, navigateToKelolaPengguna)
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiDashboard.titleRes),
                canNavigateBack = false
            )
        }
    ) { innerPadding ->
        BodyDashboard(
            daftarMenu = daftarMenu,
            sedangKeluar = viewModel.sedangKeluar,
            // Setelah sesi dihapus, PijatInApp membuka halaman Login
            onKeluar = { coroutineScope.launch { viewModel.keluar() } },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi Dashboard Admin
@Composable
fun BodyDashboard(
    daftarMenu: List<MenuAdmin>,
    sedangKeluar: Boolean,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var konfirmasiKeluar by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        HeaderSambutan(
            judul = stringResource(R.string.sapaan_admin_judul),
            subjudul = stringResource(R.string.sapaan_admin)
        )

        Column(
            modifier = Modifier.padding(horizontal = dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            Text(
                text = stringResource(R.string.judul_menu_admin),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            daftarMenu.forEach { menu ->
                ItemMenu(menu = menu)
            }

            TombolKeluar(
                sedangKeluar = sedangKeluar,
                onClick = { konfirmasiKeluar = true }
            )
        }
    }

    // Dialog konfirmasi sebelum keluar
    if (konfirmasiKeluar) {
        DeleteConfirmationDialog(
            pesanRes = R.string.tanya_keluar,
            onDeleteConfirm = {
                konfirmasiKeluar = false
                onKeluar()
            },
            onDeleteCancel = { konfirmasiKeluar = false }
        )
    }
}

// Card satu menu Admin: ikon dalam lingkaran, judul, dan keterangan
@Composable
fun ItemMenu(menu: MenuAdmin, modifier: Modifier = Modifier) {
    Card(
        onClick = menu.onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.card_elevation)
        )
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.ikon_bulat_size))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = menu.ikon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimensionResource(id = R.dimen.ikon_menu_size))
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(menu.judulRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(menu.deskripsiRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Tombol Keluar berwarna merah dengan indikator loading (dipakai juga di Profil)
@Composable
fun TombolKeluar(
    sedangKeluar: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !sedangKeluar,
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        border = BorderStroke(dimensionResource(id = R.dimen.divider_tebal), MaterialTheme.colorScheme.error),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(id = R.dimen.tinggi_tombol))
    ) {
        if (sedangKeluar) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(id = R.dimen.progress_size)),
                strokeWidth = dimensionResource(id = R.dimen.progress_stroke)
            )
        } else {
            Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Text(
                text = stringResource(R.string.keluar),
                modifier = Modifier.padding(start = dimensionResource(id = R.dimen.padding_small))
            )
        }
    }
}
