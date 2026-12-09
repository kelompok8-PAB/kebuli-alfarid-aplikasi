package com.kebulalfarid.management.data.model

data class Transaksi(
    val id: Int,
    val totalHarga: Double,
    val metodePembayaran: String,
    val tanggal: String,
    val detail: List<DetailTransaksi>?
)
