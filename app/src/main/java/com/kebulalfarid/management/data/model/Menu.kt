package com.kebulalfarid.management.data.model

import com.google.gson.annotations.SerializedName

data class Menu(
    val id: Int,
    @SerializedName("nama_menu") val namaMenu: String,
    val harga: Double,
    val kategori: String
)
