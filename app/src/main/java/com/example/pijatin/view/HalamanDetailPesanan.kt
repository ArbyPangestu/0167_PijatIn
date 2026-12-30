package com.example.pijatin.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataPesanan
import com.example.pijatin.modeldata.StatusPesanan
import com.example.pijatin.uicontroller.route.DestinasiDetailPesanan
import com.example.pijatin.viewmodel.DetailPesananViewModel
import com.example.pijatin.viewmodel.PenyediaViewModel
import com.example.pijatin.viewmodel.StatusSimpan
import com.example.pijatin.viewmodel.StatusUIDetailPesanan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

// Detail Pesanan Pelanggan: Ubah alamat, Batalkan, dan Simpan Bukti (REQ-42, 44, 45, 61)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPesananScreen(
    navigateToUbahAlamat: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailPesananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var konfirmasiBatal by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            PijatInTopAppBar(
                title = stringResource(DestinasiDetailPesanan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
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
                is StatusUIDetailPesanan.Loading -> LoadingScreen()

                is StatusUIDetailPesanan.Error -> ErrorScreen(retryAction = viewModel::getSatuPesanan)

                is StatusUIDetailPesanan.Success -> {
                    val pesanan = status.satuPesanan
                    val isiBukti = isiBerkasBukti(pesanan)

                    DetailDataPesanan(pesanan = pesanan, modifier = Modifier.fillMaxWidth())

                    if (pesanan.status == StatusPesanan.MENUNGGU) {
                        // Ubah alamat dan batalkan hanya saat status menunggu
                        OutlinedButton(
                            onClick = { navigateToUbahAlamat(pesanan.id) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.btn_ubah_alamat))
                        }

                        OutlinedButton(
                            onClick = { konfirmasiBatal = true },
                            enabled = viewModel.statusBatal !is StatusSimpan.Loading,
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(dimensionResource(id = R.dimen.divider_tebal), MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = dimensionResource(id = R.dimen.tinggi_tombol))
                        ) {
                            Text(stringResource(R.string.btn_batalkan))
                        }
                    } else {
                        // Selain menunggu: tombol Batalkan tidak tampil, Pelanggan diarahkan menghubungi Admin (REQ-45)
                        Text(
                            text = stringResource(R.string.keterangan_hubungi_admin),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    PesanGagal(statusSimpan = viewModel.statusBatal)

                    // Simpan bukti pesanan ke berkas .txt di penyimpanan internal
                    TombolProses(
                        teksRes = R.string.btn_simpan_bukti,
                        onClick = { coroutineScope.launch { viewModel.simpanBukti(isiBukti()) } },
                        enabled = true,
                        sedangProses = viewModel.statusBukti is StatusSimpan.Loading
                    )

                    if (viewModel.statusBukti is StatusSimpan.Success) {
                        PesanBerhasil(pesan = stringResource(R.string.bukti_berhasil_disimpan, pesanan.id))
                    }
                    PesanGagal(statusSimpan = viewModel.statusBukti)
                }
            }
        }
    }

    // Dialog konfirmasi sebelum membatalkan pesanan
    if (konfirmasiBatal) {
        DeleteConfirmationDialog(
            pesanRes = R.string.tanya_batal_pesanan,
            onDeleteConfirm = {
                konfirmasiBatal = false
                coroutineScope.launch { viewModel.batalkanPesanan() }
            },
            onDeleteCancel = { konfirmasiBatal = false }
        )
    }
}

// Menyusun isi berkas bukti dari strings.xml; waktu penyimpanan diambil saat tombol ditekan (REQ-62)
@Composable
fun isiBerkasBukti(pesanan: DataPesanan): () -> String {
    val pola = stringResource(R.string.isi_berkas_bukti)
    val formatWaktu = stringResource(R.string.format_waktu_simpan)
    val locale = Locale.forLanguageTag(stringResource(R.string.locale_harga))
    val tarif = formatRupiah(pesanan.tarif)
    val terapis = stringResource(R.string.format_terapis, pesanan.namaTerapis, labelGender(pesanan.gender))
    val tanggal = formatTanggal(pesanan.tanggal)
    val status = labelStatusPesanan(pesanan.status)

    return {
        val waktuSimpan = SimpleDateFormat(formatWaktu, locale).format(Date())
        String.format(
            locale, pola, pesanan.id, pesanan.namaLayanan, tarif, terapis,
            tanggal, pesanan.jam, pesanan.alamat, status, waktuSimpan
        )
    }
}

// Card detail pesanan sebagai rincian tagihan (REQ-42)
@Composable
fun DetailDataPesanan(
    pesanan: DataPesanan,
    modifier: Modifier = Modifier
) {
    val kosong = stringResource(R.string.tanpa_data)

    KartuDetail(modifier = modifier) {
        // Nomor pesanan dan status
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.format_nomor_pesanan, pesanan.id),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            LabelStatus(
                teks = labelStatusPesanan(pesanan.status),
                warna = warnaStatusPesanan(pesanan.status)
            )
        }
        HorizontalDivider(thickness = dimensionResource(id = R.dimen.divider_tebal))

        // Layanan dan jadwal
        BarisDetailData(labelResID = R.string.label_detail_layanan, itemDetail = pesanan.namaLayanan)
        BarisDetailData(
            labelResID = R.string.label_detail_durasi,
            itemDetail = stringResource(R.string.format_durasi, pesanan.durasiMenit)
        )
        BarisDetailData(
            labelResID = R.string.label_detail_terapis,
            itemDetail = stringResource(R.string.format_terapis, pesanan.namaTerapis, labelGender(pesanan.gender))
        )
        BarisDetailData(labelResID = R.string.label_detail_tanggal, itemDetail = formatTanggal(pesanan.tanggal))
        BarisDetailData(labelResID = R.string.label_detail_jam, itemDetail = pesanan.jam)
        HorizontalDivider(thickness = dimensionResource(id = R.dimen.divider_tebal))

        // Data Pelanggan dan alamat kunjungan
        BarisDetailData(labelResID = R.string.label_detail_nama, itemDetail = pesanan.namaPelanggan ?: kosong)
        BarisDetailData(labelResID = R.string.label_detail_whatsapp, itemDetail = pesanan.noWhatsapp ?: kosong)
        BarisDetailPanjang(labelResID = R.string.label_detail_alamat, itemDetail = pesanan.alamat)
        BarisTautanMaps(link = pesanan.linkMaps)
        HorizontalDivider(thickness = dimensionResource(id = R.dimen.divider_tebal))

        // Rincian tagihan
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.label_total_tagihan),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatRupiah(pesanan.tarif),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Text(
            text = stringResource(R.string.keterangan_bayar_tunai),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
