package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiFormPesanan : DestinasiNavigasi {
    override val route = "form_pesanan"
    override val titleRes = R.string.form_pesanan

    // Argumen id layanan dan id jadwal yang dipilih
    const val layananIdArg = "idLayanan"
    const val jadwalIdArg = "idJadwal"
    val routeWithArgs = "$route/{$layananIdArg}/{$jadwalIdArg}"
}
