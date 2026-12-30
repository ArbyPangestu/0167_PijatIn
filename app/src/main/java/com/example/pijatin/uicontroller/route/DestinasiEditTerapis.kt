package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiEditTerapis : DestinasiNavigasi {
    override val route = "edit_terapis"
    override val titleRes = R.string.edit_terapis

    // Argumen id terapis pada route
    const val itemIdArg = "idTerapis"
    val routeWithArgs = "$route/{$itemIdArg}"
}
