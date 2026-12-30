package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiIsiBukti : DestinasiNavigasi {
    override val route = "isi_bukti"
    override val titleRes = R.string.isi_bukti

    // Argumen nama berkas bukti pada route
    const val itemNamaArg = "namaBerkas"
    val routeWithArgs = "$route/{$itemNamaArg}"
}
