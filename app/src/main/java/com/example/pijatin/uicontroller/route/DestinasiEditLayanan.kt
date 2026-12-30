package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiEditLayanan : DestinasiNavigasi {
    override val route = "edit_layanan"
    override val titleRes = R.string.edit_layanan

    // Argumen id layanan pada route
    const val itemIdArg = "idLayanan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
