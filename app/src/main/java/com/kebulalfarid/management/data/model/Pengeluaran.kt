package com.kebulalfarid.management.data.model

data class Pengeluaran(
    val id: Long,
    val kategori: String?,
    val keterangan: String,
    val jumlah: Double,
    val tanggal: String
)
