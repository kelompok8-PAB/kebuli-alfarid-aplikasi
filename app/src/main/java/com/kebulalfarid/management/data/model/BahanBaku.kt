package com.kebulalfarid.management.data.model

data class BahanBaku(
    val id: Int,
    val namaBahan: String,
    val satuan: String,
    val stok: Double,
    val stok_minimum: Double? = 5.0
) {
    val stokMinimum: Double
        get() = stok_minimum ?: 5.0
}
