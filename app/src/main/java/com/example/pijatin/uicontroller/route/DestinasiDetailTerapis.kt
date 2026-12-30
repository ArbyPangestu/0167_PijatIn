package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiDetailTerapis : DestinasiNavigasi {
    override val route = "detail_terapis"
    override val titleRes = R.string.detail_terapis

    // Argumen id terapis pada route
    const val itemIdArg = "idTerapis"
    val routeWithArgs = "$route/{$itemIdArg}"
}
