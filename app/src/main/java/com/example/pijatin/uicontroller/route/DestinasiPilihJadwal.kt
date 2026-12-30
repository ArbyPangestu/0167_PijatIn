package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiPilihJadwal : DestinasiNavigasi {
    override val route = "pilih_jadwal"
    override val titleRes = R.string.pilih_jadwal

    // Argumen id layanan yang akan dipesan
    const val itemIdArg = "idLayanan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
