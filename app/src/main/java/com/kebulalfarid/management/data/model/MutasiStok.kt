package com.kebulalfarid.management.data.model

data class MutasiStok(
    val id: Int,
    val bahanBakuId: Int,
    val jumlah: Double,
    val tipe: String,
    val keterangan: String,
    val tanggal: String
)
