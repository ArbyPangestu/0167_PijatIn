package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiDetailPesanan : DestinasiNavigasi {
    override val route = "detail_pesanan"
    override val titleRes = R.string.detail_pesanan

    // Argumen id pesanan pada route
    const val itemIdArg = "idPesanan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
