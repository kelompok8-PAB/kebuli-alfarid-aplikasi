package com.kebulalfarid.management.data.model

data class Resep(
    val id: Int,
    val menuId: Int,
    val bahanBakuId: Int,
    val jumlahDibutuhkan: Double
)
