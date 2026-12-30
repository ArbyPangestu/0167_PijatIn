package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiEditPengguna : DestinasiNavigasi {
    override val route = "edit_pengguna"
    override val titleRes = R.string.edit_pengguna

    // Argumen id pengguna pada route
    const val itemIdArg = "idPengguna"
    val routeWithArgs = "$route/{$itemIdArg}"
}
