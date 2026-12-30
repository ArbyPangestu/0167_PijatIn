package com.example.pijatin.uicontroller.route

import com.example.pijatin.R

object DestinasiUbahAlamat : DestinasiNavigasi {
    override val route = "ubah_alamat"
    override val titleRes = R.string.ubah_alamat

    // Argumen id pesanan yang alamatnya diubah
    const val itemIdArg = "idPesanan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
