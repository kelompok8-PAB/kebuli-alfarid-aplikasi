package com.kebulalfarid.management.data.model

import com.google.gson.annotations.SerializedName

data class Transaksi(
    val id: Long,
    @SerializedName("tipe_penjualan") val tipePenjualan: String,
    val channel: String?,
    @SerializedName("total_harga") val totalHarga: Double,
    @SerializedName("metode_pembayaran") val metodePembayaran: String,
    val status: String,
    val catatan: String?,
    val tanggal: String,
    val details: List<DetailTransaksi>?
)
