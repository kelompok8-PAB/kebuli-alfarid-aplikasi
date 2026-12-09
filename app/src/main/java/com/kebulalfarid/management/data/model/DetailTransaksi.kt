package com.kebulalfarid.management.data.model

data class DetailTransaksi(
    val id: Int,
    val transaksiId: Int,
    val menuId: Int,
    val jumlah: Int,
    val subtotal: Double
)
