package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiDetailLayanan : DestinasiNavigasi {
    override val route = "detail_layanan"
    override val titleRes = R.string.detail_layanan

    // Argumen id layanan pada route
    const val itemIdArg = "idLayanan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
