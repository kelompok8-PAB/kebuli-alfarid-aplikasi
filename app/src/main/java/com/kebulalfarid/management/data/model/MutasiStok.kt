package com.kebulalfarid.management.data.model

import com.google.gson.annotations.SerializedName

data class MutasiStok(
    val id: Int,
    @SerializedName("bahan_baku_id") val bahanBakuId: Int = 0,
    @SerializedName("nama_bahan") val namaBahan: String? = null,
    val satuan: String? = null,
    val jumlah: Double = 0.0,
    val tipe: String? = "",
    val keterangan: String? = "",
    val tanggal: String? = ""
)
