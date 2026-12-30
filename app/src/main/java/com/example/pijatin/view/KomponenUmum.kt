package com.example.pijatin.view

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.pijatin.R
import com.example.pijatin.viewmodel.BatasInput
import com.example.pijatin.viewmodel.PesanValidasi
import com.example.pijatin.viewmodel.StatusSimpan
import java.text.NumberFormat
import java.util.Locale

// Tampilan saat data sedang dimuat
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Image(
        modifier = modifier.size(dimensionResource(id = R.dimen.loading_img_size)),
        painter = painterResource(R.drawable.loading_img),
        contentDescription = stringResource(R.string.loading)
    )
}

// Tampilan saat data gagal dimuat
@Composable
fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.gagal),
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
        )
        Button(onClick = retryAction) {
            Text(stringResource(R.string.retry))
        }
    }
}

// Teks jika daftar kosong atau pencarian tidak menemukan data
@Composable
fun TeksDataKosong(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.deskripsi_no_item),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium))
    )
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
        modifier = modifier.fillMaxWidth()
    ) {
        if (sedangProses) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(id = R.dimen.progress_size)),
                strokeWidth = dimensionResource(id = R.dimen.progress_stroke)
            )
        } else {
            Text(stringResource(teksRes))
        }
    }
}

// Pesan gagal dari server (jika ada) atau pesan cadangan dari strings.xml
@Composable
fun PesanGagal(statusSimpan: StatusSimpan, modifier: Modifier = Modifier) {
    if (statusSimpan is StatusSimpan.Error) {
        Text(
            text = statusSimpan.pesanServer ?: stringResource(statusSimpan.pesanRes),
            color = MaterialTheme.colorScheme.error,
            modifier = modifier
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
fun TeksBantuanInput(pesan: PesanValidasi?, @StringRes petunjukRes: Int? = null) {
    when {
        pesan != null -> Text(teksValidasi(pesan))
        petunjukRes != null -> Text(stringResource(petunjukRes))
    }
}

// Mengubah angka harga menjadi format rupiah, contoh: Rp 100.000
@Composable
fun formatRupiah(harga: Int): String {
    val locale = Locale.forLanguageTag(stringResource(R.string.locale_harga))
    val angka = NumberFormat.getNumberInstance(locale).format(harga)
    return stringResource(R.string.format_harga, angka)
}

// Satu baris detail: label di kiri, nilai di kanan
@Composable
fun BarisDetailData(
    @StringRes labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Text(stringResource(labelResID))
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = itemDetail,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = dimensionResource(id = R.dimen.padding_small))
        )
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
                Text(stringResource(R.string.yes))
            }
        }
    )
}
