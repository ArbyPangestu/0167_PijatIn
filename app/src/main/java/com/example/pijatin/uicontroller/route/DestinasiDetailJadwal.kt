package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiDetailJadwal : DestinasiNavigasi {
    override val route = "detail_jadwal"
    override val titleRes = R.string.detail_jadwal

    // Argumen id jadwal pada route
    const val itemIdArg = "idJadwal"
    val routeWithArgs = "$route/{$itemIdArg}"
}
