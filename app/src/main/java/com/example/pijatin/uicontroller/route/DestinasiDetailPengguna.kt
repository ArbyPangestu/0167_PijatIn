package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiDetailPengguna : DestinasiNavigasi {
    override val route = "detail_pengguna"
    override val titleRes = R.string.detail_pengguna

    // Argumen id pengguna pada route
    const val itemIdArg = "idPengguna"
    val routeWithArgs = "$route/{$itemIdArg}"
}
