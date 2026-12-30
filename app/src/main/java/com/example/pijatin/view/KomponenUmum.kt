package com.example.pijatin.view

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.example.pijatin.R
import com.example.pijatin.ui.theme.TRANSPARANSI_LABEL
import com.example.pijatin.viewmodel.BatasInput
import com.example.pijatin.viewmodel.PesanValidasi
import com.example.pijatin.viewmodel.StatusSimpan
import java.text.NumberFormat
import java.util.Locale

// Tampilan saat data sedang dimuat
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_extra_large)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.loading),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Tampilan saat data gagal dimuat
@Composable
fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_extra_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium), Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(dimensionResource(id = R.dimen.ikon_bulat_size))
        )
        Text(
            text = stringResource(R.string.gagal),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Button(onClick = retryAction, shape = MaterialTheme.shapes.small) {
            Text(stringResource(R.string.retry))
        }
    }
}

// Teks jika daftar kosong atau pencarian tidak menemukan data
@Composable
fun TeksDataKosong(modifier: Modifier = Modifier, @StringRes pesanRes: Int = R.string.deskripsi_no_item) {
    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_extra_large)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimensionResource(id = R.dimen.ikon_bulat_size))
        )
        Text(
            text = stringResource(pesanRes),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Logo PijatIn di dalam lingkaran
@Composable
fun LogoBulat(
    modifier: Modifier = Modifier,
    warnaLatar: Color = MaterialTheme.colorScheme.primary,
    warnaLogo: Color = MaterialTheme.colorScheme.onPrimary
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(warnaLatar),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_logo_pijatin),
            contentDescription = null,
            tint = warnaLogo,
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_small))
        )
    }
}

// Header berwarna gradasi untuk sambutan di bagian atas halaman utama
@Composable
fun HeaderSambutan(
    judul: String,
    subjudul: String,
    modifier: Modifier = Modifier
) {
    val warnaGradasi = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    val sudut = dimensionResource(id = R.dimen.sudut_sangat_besar)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = sudut, bottomEnd = sudut))
            .background(Brush.linearGradient(warnaGradasi))
            .padding(dimensionResource(id = R.dimen.padding_large)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        LogoBulat(
            warnaLatar = MaterialTheme.colorScheme.onPrimary,
            warnaLogo = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(dimensionResource(id = R.dimen.logo_kecil_size))
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = subjudul,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

// Label status berbentuk kapsul berwarna (contoh: Menunggu, Tersedia, Aktif)
@Composable
fun LabelStatus(teks: String, warna: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = warna.copy(alpha = TRANSPARANSI_LABEL),
        contentColor = warna
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = dimensionResource(id = R.dimen.padding_medium),
                vertical = dimensionResource(id = R.dimen.padding_extra_small)
            )
        )
    }
}

// Kolom pencarian, panjang kata kunci dibatasi sama dengan backend
@Composable
fun KolomCari(
    kataCari: String,
    onKataCariChange: (String) -> Unit,
    @StringRes labelRes: Int,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = kataCari,
        onValueChange = { onKataCariChange(it.take(BatasInput.KATA_CARI_MAKS)) },
        label = { Text(stringResource(labelRes)) },
        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth()
    )
}

// Tombol simpan/kirim: menampilkan indikator loading selama proses berjalan
@Composable
fun TombolProses(
    @StringRes teksRes: Int,
    onClick: () -> Unit,
    enabled: Boolean,
    sedangProses: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled && !sedangProses,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(id = R.dimen.tinggi_tombol))
    ) {
        if (sedangProses) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(id = R.dimen.progress_size)),
                strokeWidth = dimensionResource(id = R.dimen.progress_stroke)
            )
        } else {
            Text(stringResource(teksRes), fontWeight = FontWeight.Bold)
        }
    }
}

// Pesan gagal dari server (jika ada) atau pesan cadangan dari strings.xml
@Composable
fun PesanGagal(statusSimpan: StatusSimpan, modifier: Modifier = Modifier) {
    if (statusSimpan is StatusSimpan.Error) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ) {
            Text(
                text = statusSimpan.pesanServer ?: stringResource(statusSimpan.pesanRes),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
            )
        }
    }
}

// Pesan berhasil berwarna hijau (contoh: profil atau bukti berhasil disimpan)
@Composable
fun PesanBerhasil(pesan: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
        )
    }
}

// Menyusun teks pesan validasi dari strings.xml, angka ditulis dengan format Indonesia
@Composable
fun teksValidasi(pesan: PesanValidasi): String {
    val locale = Locale.forLanguageTag(stringResource(R.string.locale_harga))
    val formatAngka = NumberFormat.getNumberInstance(locale)
    val label = pesan.labelRes?.let { stringResource(it) }
    val satuan = pesan.satuanRes?.let { stringResource(it) }
    val argumen = listOfNotNull(label) + pesan.angka.map { formatAngka.format(it) } + listOfNotNull(satuan)
    return stringResource(pesan.pesanRes, *argumen.toTypedArray())
}

// Teks bantuan di bawah kolom input, berwarna merah jika ada kesalahan
@Composable
fun TeksBantuanInput(pesan: PesanValidasi?, @StringRes petunjukRes: Int? = null, vararg batas: Int) {
    when {
        pesan != null -> Text(teksValidasi(pesan))
        petunjukRes != null -> Text(stringResource(petunjukRes, *batas.toTypedArray()))
    }
}

// Mengubah angka harga menjadi format rupiah, contoh: Rp 100.000
@Composable
fun formatRupiah(harga: Int): String {
    val locale = Locale.forLanguageTag(stringResource(R.string.locale_harga))
    val angka = NumberFormat.getNumberInstance(locale).format(harga)
    return stringResource(R.string.format_harga, angka)
}

// Card detail berwarna putih berisi baris-baris detail
@Composable
fun KartuDetail(
    modifier: Modifier = Modifier,
    isi: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(id = R.dimen.card_elevation))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            isi()
        }
    }
}

// Satu baris detail: label di kiri, nilai di kanan
@Composable
fun BarisDetailData(
    @StringRes labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(labelResID),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = itemDetail,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = dimensionResource(id = R.dimen.padding_small))
        )
    }
}

// Detail berisi teks panjang (contoh: alamat) yang ditulis di bawah label
@Composable
fun BarisDetailPanjang(
    @StringRes labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(labelResID),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = itemDetail, fontWeight = FontWeight.Bold)
    }
}

// Tautan Google Maps yang dapat diketuk untuk dibuka di aplikasi peta atau browser
@Composable
fun BarisTautanMaps(link: String?, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val pesanGagalBuka = stringResource(R.string.tautan_gagal_dibuka)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.label_detail_link_maps),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (link.isNullOrBlank()) {
            Text(text = stringResource(R.string.tanpa_data), fontWeight = FontWeight.Bold)
        } else {
            Text(
                text = link,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable {
                    try {
                        uriHandler.openUri(link)
                    } catch (e: Exception) {
                        // Tidak ada aplikasi peta atau browser, aplikasi tetap berjalan
                        Toast.makeText(context, pesanGagalBuka, Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}

// Dialog konfirmasi sebelum menghapus, membatalkan, atau keluar
@Composable
fun DeleteConfirmationDialog(
    @StringRes pesanRes: Int,
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = { },
        icon = { Icon(imageVector = Icons.Default.Warning, contentDescription = null) },
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(stringResource(pesanRes)) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text(stringResource(R.string.no))
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text(stringResource(R.string.yes), color = MaterialTheme.colorScheme.error)
            }
        }
    )
}

// Card putih membulat untuk satu item pada daftar (layanan, jadwal, pesanan, terapis, pengguna, bukti)
@Composable
fun KartuDaftar(
    modifier: Modifier = Modifier,
    isi: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(id = R.dimen.card_elevation))
    ) {
        isi()
    }
}
