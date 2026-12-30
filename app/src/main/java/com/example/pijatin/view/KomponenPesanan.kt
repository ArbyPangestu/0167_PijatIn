package com.example.pijatin.view

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.pijatin.R
import com.example.pijatin.modeldata.GenderTerapis
import com.example.pijatin.modeldata.StatusPesanan
import com.example.pijatin.uicontroller.route.DestinasiBeranda
import com.example.pijatin.uicontroller.route.DestinasiBukti
import com.example.pijatin.uicontroller.route.DestinasiProfil
import com.example.pijatin.uicontroller.route.DestinasiRiwayat
import com.example.pijatin.viewmodel.BatasInput
import com.example.pijatin.viewmodel.DetailDataDiri
import com.example.pijatin.viewmodel.UIStateDataDiri
import com.example.pijatin.viewmodel.tampilJika
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Satu menu pada bar navigasi bawah Pelanggan
data class MenuPelanggan(
    val route: String,
    @StringRes val labelRes: Int,
    val ikon: ImageVector
)

// Menu Pelanggan: layanan, riwayat pesanan, bukti tersimpan, dan profil (REQ-9)
private val daftarMenuPelanggan = listOf(
    MenuPelanggan(DestinasiBeranda.route, R.string.menu_layanan, Icons.Default.Home),
    MenuPelanggan(DestinasiRiwayat.route, R.string.menu_riwayat, Icons.AutoMirrored.Filled.List),
    MenuPelanggan(DestinasiBukti.route, R.string.menu_bukti, Icons.Default.CheckCircle),
    MenuPelanggan(DestinasiProfil.route, R.string.menu_profil, Icons.Default.Person)
)

// Bar navigasi bawah untuk halaman utama Pelanggan
@Composable
fun PelangganBottomBar(
    ruteAktif: String,
    onPilihMenu: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        daftarMenuPelanggan.forEach { menu ->
            NavigationBarItem(
                selected = ruteAktif == menu.route,
                onClick = { if (ruteAktif != menu.route) onPilihMenu(menu.route) },
                icon = { Icon(imageVector = menu.ikon, contentDescription = null) },
                label = { Text(stringResource(menu.labelRes)) }
            )
        }
    }
}

// Teks gender terapis: L = Laki-laki, P = Perempuan
@Composable
fun labelGender(gender: String): String = when (gender) {
    GenderTerapis.LAKI_LAKI -> stringResource(R.string.gender_laki)
    GenderTerapis.PEREMPUAN -> stringResource(R.string.gender_perempuan)
    else -> gender
}

// Teks status pesanan untuk ditampilkan
@Composable
fun labelStatusPesanan(status: String): String = when (status) {
    StatusPesanan.MENUNGGU -> stringResource(R.string.status_menunggu)
    StatusPesanan.DIKONFIRMASI -> stringResource(R.string.status_dikonfirmasi)
    StatusPesanan.SELESAI -> stringResource(R.string.status_selesai)
    StatusPesanan.DIBATALKAN -> stringResource(R.string.status_dibatalkan)
    else -> status
}

// Warna status pesanan
@Composable
fun warnaStatusPesanan(status: String): Color = when (status) {
    StatusPesanan.MENUNGGU -> MaterialTheme.colorScheme.tertiary
    StatusPesanan.DIKONFIRMASI -> MaterialTheme.colorScheme.secondary
    StatusPesanan.SELESAI -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.error
}

// Mengubah tanggal yyyy-MM-dd menjadi format Indonesia, contoh: Kamis, 31 Desember 2026
@Composable
fun formatTanggal(tanggal: String): String {
    val formatApi = stringResource(R.string.format_tanggal)
    val formatTampil = stringResource(R.string.format_tanggal_tampil)
    val locale = Locale.forLanguageTag(stringResource(R.string.locale_harga))
    return remember(tanggal, formatApi, formatTampil, locale) {
        try {
            val hasil = SimpleDateFormat(formatApi, Locale.US).parse(tanggal)
            if (hasil != null) SimpleDateFormat(formatTampil, locale).format(hasil) else tanggal
        } catch (e: Exception) {
            tanggal
        }
    }
}

// Baris pilihan filter (contoh: status pesanan atau gender terapis); nilai kosong berarti semua
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterPilihan(
    pilihan: List<Pair<String, String>>,
    dipilih: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        pilihan.forEach { (nilai, label) ->
            FilterChip(
                selected = dipilih == nilai,
                onClick = { onPilih(nilai) },
                label = { Text(label) }
            )
        }
    }
}

// Kolom tanggal dengan kalender; hanya hari ini dan setelahnya yang dapat dipilih
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanggalField(
    value: String,
    onDateSelected: (String) -> Unit,
    @StringRes labelRes: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false
) {
    var tampilDialog by rememberSaveable { mutableStateOf(false) }

    // Format tanggal diambil dari strings.xml
    val formatTanggal = stringResource(R.string.format_tanggal)
    val zonaWaktu = stringResource(R.string.zona_waktu)

    // Batas tanggal = hari ini (menurut zona waktu HP) dalam format UTC milik DatePicker
    val batasHariIni = remember(zonaWaktu) {
        val hariIni = Calendar.getInstance()
        Calendar.getInstance(TimeZone.getTimeZone(zonaWaktu)).apply {
            clear()
            set(
                hariIni.get(Calendar.YEAR),
                hariIni.get(Calendar.MONTH),
                hariIni.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    // Kolom tanggal (diklik untuk membuka kalender)
    Box(modifier = modifier) {
        OutlinedTextField(
            value = if (value.isBlank()) "" else formatTanggal(value),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(labelRes)) },
            trailingIcon = { Icon(imageVector = Icons.Default.DateRange, contentDescription = null) },
            isError = isError,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { tampilDialog = true }
        )
    }

    // Dialog kalender
    if (tampilDialog) {
        val pickerState = rememberDatePickerState(
            // Tanggal yang sudah lewat tidak dapat dipilih
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis >= batasHariIni
            }
        )

        DatePickerDialog(
            onDismissRequest = { tampilDialog = false },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat(formatTanggal, Locale.US).apply {
                                timeZone = TimeZone.getTimeZone(zonaWaktu)
                            }
                            onDateSelected(formatter.format(Date(millis)))
                        }
                        tampilDialog = false
                    }
                ) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialog = false }) {
                    Text(stringResource(R.string.batal))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

// Form data diri: nama, nomor WhatsApp, alamat, dan tautan Google Maps (REQ-37)
@Composable
fun FormDataDiri(
    uiState: UIStateDataDiri,
    onValueChange: (DetailDataDiri) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hanyaAlamat: Boolean = false,
    wajibLengkap: Boolean = true
) {
    val detail = uiState.detailDataDiri

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        if (!hanyaAlamat) {
            var namaDisentuh by rememberSaveable { mutableStateOf(false) }
            val galatNamaTampil = uiState.galatNama.tampilJika(detail.nama, namaDisentuh)
            // Nama: hanya huruf dan spasi, 3-100 karakter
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

            var whatsappDisentuh by rememberSaveable { mutableStateOf(false) }
            val galatWhatsappTampil = uiState.galatWhatsapp.tampilJika(detail.noWhatsapp, whatsappDisentuh)
            // Nomor WhatsApp: hanya angka 10-15 digit, diawali 08 atau 62
            OutlinedTextField(
                value = detail.noWhatsapp,
                onValueChange = {
                    whatsappDisentuh = true
                    onValueChange(detail.copy(noWhatsapp = it.filter { c -> c.isDigit() }.take(BatasInput.WHATSAPP_MAKS)))
                },
                label = {
                    Text(stringResource(if (wajibLengkap) R.string.field_whatsapp else R.string.field_whatsapp_opsional))
                },
                isError = galatWhatsappTampil != null,
                supportingText = { TeksBantuanInput(galatWhatsappTampil, R.string.petunjuk_whatsapp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                singleLine = true
            )
        }

        var alamatDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatAlamatTampil = uiState.galatAlamat.tampilJika(detail.alamat, alamatDisentuh)
        // Alamat beberapa baris dengan contoh patokan
        OutlinedTextField(
            value = detail.alamat,
            onValueChange = { alamatDisentuh = true; onValueChange(detail.copy(alamat = it.take(BatasInput.ALAMAT_MAKS))) },
            label = {
                Text(stringResource(if (wajibLengkap || hanyaAlamat) R.string.field_alamat else R.string.field_alamat_opsional))
            },
            isError = galatAlamatTampil != null,
            supportingText = { TeksBantuanInput(galatAlamatTampil, R.string.petunjuk_alamat) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            minLines = 3
        )

        var linkMapsDisentuh by rememberSaveable { mutableStateOf(false) }
        val galatLinkMapsTampil = uiState.galatLinkMaps.tampilJika(detail.linkMaps, linkMapsDisentuh)
        // Tautan Google Maps (opsional)
        OutlinedTextField(
            value = detail.linkMaps,
            onValueChange = {
                linkMapsDisentuh = true
                onValueChange(detail.copy(linkMaps = it.filterNot { c -> c.isWhitespace() }.take(BatasInput.LINK_MAPS_MAKS)))
            },
            label = { Text(stringResource(R.string.field_link_maps)) },
            isError = galatLinkMapsTampil != null,
            supportingText = { TeksBantuanInput(galatLinkMapsTampil, R.string.petunjuk_link_maps) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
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
