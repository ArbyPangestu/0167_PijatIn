package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiDetailLayananAdmin : DestinasiNavigasi {
    override val route = "detail_layanan_admin"
    override val titleRes = R.string.detail_layanan

    // Memakai DetailLayananViewModel yang sama dengan Pelanggan, jadi nama argumennya disamakan
    const val itemIdArg = DestinasiDetailLayanan.itemIdArg
    val routeWithArgs = "$route/{$itemIdArg}"
}
