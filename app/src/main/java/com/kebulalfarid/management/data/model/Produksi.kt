package com.kebulalfarid.management.data.model

import com.google.gson.annotations.SerializedName

data class Produksi(
    val id: Int,
    @SerializedName("menu_id") val menuId: Int = 0,
    @SerializedName("nama_menu") val namaMenu: String? = null,
    @SerializedName("jumlah_produksi") val jumlahProduksi: Int = 0,
    val tanggal: String? = "",
    val keterangan: String? = ""
)
