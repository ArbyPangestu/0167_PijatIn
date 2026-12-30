package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiEditJadwal : DestinasiNavigasi {
    override val route = "edit_jadwal"
    override val titleRes = R.string.edit_jadwal

    // Argumen id jadwal pada route
    const val itemIdArg = "idJadwal"
    val routeWithArgs = "$route/{$itemIdArg}"
}
