package com.kebulalfarid.management.data.model

import com.google.gson.annotations.SerializedName

data class Pengeluaran(
    val id: Long,
    val kategori: String?,
    val keterangan: String,
    val jumlah: Double,
    val tanggal: String,
    @SerializedName("bukti_url") val buktiUrl: String? = null
)
