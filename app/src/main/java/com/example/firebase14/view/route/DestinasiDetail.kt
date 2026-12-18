package com.example.firebase14.view.route

import com.example.firebase14.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_siswa"
    override val titleRes = R.string.detail_siswa
    const val itemIdArg = "idSiswa"
    val routeWithArgs = "$route/{$itemIdArg}"

    fun buatRute(id: Long) = "$route/$id"
}
