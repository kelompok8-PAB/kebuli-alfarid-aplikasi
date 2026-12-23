package com.kebulalfarid.management.data.model

import com.google.gson.annotations.SerializedName

data class BahanBaku(
    val id: Int,
    @SerializedName("nama_bahan") val namaBahan: String = "",
    val satuan: String = "",
    val stok: Double = 0.0,
    @SerializedName("stok_minimum") val stok_minimum: Double? = 5.0
) {
    val stokMinimum: Double
        get() = stok_minimum ?: 5.0

    val isStokMinimum: Boolean
        get() = stok <= stokMinimum
}
