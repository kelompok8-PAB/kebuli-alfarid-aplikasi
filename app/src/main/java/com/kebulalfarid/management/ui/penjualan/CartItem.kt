package com.kebulalfarid.management.ui.penjualan

/**
 * Satu baris item pada keranjang transaksi kasir.
 * Harga satuan diambil dari data menu (API), bisa diubah manual oleh kasir.
 */
data class CartItem(
    val menuId: Int,
    val namaMenu: String,
    val hargaSatuan: Double,
    var qty: Int
) {
    val subtotal: Double
        get() = hargaSatuan * qty
}
