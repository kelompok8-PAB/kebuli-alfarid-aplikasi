package com.kebulalfarid.management.data.model

import com.google.gson.annotations.SerializedName

data class DetailTransaksi(
    val id: Int,
    @SerializedName("transaksi_id") val transaksiId: Int,
    @SerializedName("menu_id") val menuId: Int,
    val jumlah: Int,
    val subtotal: Double,
    val menu: Menu? = null
)
