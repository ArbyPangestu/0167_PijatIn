package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiDetailPesananAdmin : DestinasiNavigasi {
    override val route = "detail_pesanan_admin"
    override val titleRes = R.string.detail_pesanan

    // Argumen id pesanan pada route
    const val itemIdArg = "idPesanan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
