package com.kebulalfarid.management.data.owner

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

sealed class OwnerUiState<out T> {
    object Loading : OwnerUiState<Nothing>()
    data class Success<T>(val data: T) : OwnerUiState<T>()
    data class Empty(val message: String) : OwnerUiState<Nothing>()
    data class Error(val message: String) : OwnerUiState<Nothing>()
}

data class OwnerPeriodFilter(
    val filterType: String = "month", // date, month, year, range, all
    val date: String? = null,
    val month: String? = currentMonth(),
    val year: Int? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val displayLabel: String = currentMonthLabel()
) {
    fun toQueryMap(): Map<String, String> {
        val map = mutableMapOf("filter_type" to filterType)
        when (filterType) {
            "date" -> date?.let { map["date"] = it }
            "month" -> month?.let { map["month"] = it }
            "year" -> year?.let { map["year"] = it.toString() }
            "range" -> {
                startDate?.let { map["start_date"] = it }
                endDate?.let { map["end_date"] = it }
            }
        }
        return map
    }

    companion object {
        fun defaultMonth(): OwnerPeriodFilter = OwnerPeriodFilter()

        fun currentMonth(): String {
            return SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Calendar.getInstance().time)
        }

        fun currentMonthLabel(): String {
            return SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(Calendar.getInstance().time)
        }

        fun todayDate(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
        }
    }
}

data class OwnerPeriodeInfo(
    val type: String = "month",
    @SerializedName("start_date") val startDate: String? = null,
    @SerializedName("end_date") val endDate: String? = null,
    val label: String = "-",
    @SerializedName("file_suffix") val fileSuffix: String = ""
)

// ==================== DASHBOARD ====================

data class OwnerDashboardData(
    val periode: OwnerPeriodeInfo = OwnerPeriodeInfo(),
    val summary: OwnerDashboardSummary = OwnerDashboardSummary(),
    @SerializedName("sales_trend") val salesTrend: List<SalesTrendPoint> = emptyList(),
    @SerializedName("online_vs_offline") val onlineVsOffline: OnlineVsOfflineData = OnlineVsOfflineData(),
    @SerializedName("finance_summary") val financeSummary: FinanceSummaryNumbers = FinanceSummaryNumbers(),
    @SerializedName("inventory_summary") val inventorySummary: InventorySummaryBox = InventorySummaryBox(),
    @SerializedName("recent_activities") val recentActivities: RecentActivitiesData = RecentActivitiesData()
)

data class OwnerDashboardSummary(
    @SerializedName("total_penjualan") val totalPenjualan: Double = 0.0,
    @SerializedName("total_transaksi") val totalTransaksi: Int = 0,
    @SerializedName("total_produksi") val totalProduksi: Int = 0,
    @SerializedName("jumlah_menu_diproduksi") val jumlahMenuDiproduksi: Int = 0,
    @SerializedName("total_pemasukan") val totalPemasukan: Double = 0.0,
    @SerializedName("total_pengeluaran") val totalPengeluaran: Double = 0.0,
    @SerializedName("selisih_keuangan") val selisihKeuangan: Double = 0.0,
    @SerializedName("total_bahan_baku") val totalBahanBaku: Int = 0,
    @SerializedName("jumlah_stok_minimum") val jumlahStokMinimum: Int = 0,
    @SerializedName("jumlah_hampir_minimum") val jumlahHampirMinimum: Int = 0
)

data class SalesTrendPoint(
    val label: String = "",
    val tanggal: String? = null,
    val total: Double = 0.0,
    val count: Int = 0
)

data class OnlineVsOfflineData(
    val online: Double = 0.0,
    val offline: Double = 0.0,
    @SerializedName("online_count") val onlineCount: Int = 0,
    @SerializedName("offline_count") val offlineCount: Int = 0,
    val total: Double = 0.0
)

data class FinanceSummaryNumbers(
    @SerializedName("total_pemasukan") val totalPemasukan: Double = 0.0,
    @SerializedName("total_pengeluaran") val totalPengeluaran: Double = 0.0,
    val selisih: Double = 0.0
)

data class InventorySummaryBox(
    @SerializedName("total_bahan_baku") val totalBahanBaku: Int = 0,
    @SerializedName("jumlah_stok_minimum") val jumlahStokMinimum: Int = 0,
    @SerializedName("jumlah_hampir_minimum") val jumlahHampirMinimum: Int = 0,
    @SerializedName("batas_minimum") val batasMinimum: Double = 10.0,
    @SerializedName("attention_items") val attentionItems: List<OwnerBahanBakuItem> = emptyList()
)

data class RecentActivitiesData(
    val transaksi: List<RecentTxItem> = emptyList(),
    val produksi: List<RecentProdItem> = emptyList(),
    val stok: List<RecentStockItem> = emptyList()
)

data class RecentTxItem(
    val id: Long = 0,
    @SerializedName("nomor_transaksi") val nomorTransaksi: String = "",
    val tanggal: String = "",
    val jenis: String = "",
    @SerializedName("total_harga") val totalHarga: Double = 0.0,
    val status: String = ""
)

data class RecentProdItem(
    val id: Long = 0,
    val tanggal: String = "",
    @SerializedName("nama_menu") val namaMenu: String = "",
    @SerializedName("jumlah_produksi") val jumlahProduksi: Int = 0
)

data class RecentStockItem(
    val id: Long = 0,
    val tanggal: String = "",
    @SerializedName("nama_bahan") val namaBahan: String = "",
    val satuan: String = "",
    val tipe: String = "",
    val jumlah: Double = 0.0,
    val keterangan: String = ""
)

// ==================== PRODUKSI & PERSEDIAAN ====================

data class OwnerProductionData(
    val periode: OwnerPeriodeInfo = OwnerPeriodeInfo(),
    val summary: OwnerProductionSummary = OwnerProductionSummary(),
    val history: List<OwnerProductionItem> = emptyList()
)

data class OwnerProductionSummary(
    @SerializedName("total_produksi") val totalProduksi: Int = 0,
    @SerializedName("jumlah_menu_diproduksi") val jumlahMenuDiproduksi: Int = 0,
    @SerializedName("jumlah_catatan") val jumlahCatatan: Int = 0
)

data class OwnerProductionItem(
    val id: Long = 0,
    val tanggal: String = "",
    @SerializedName("menu_id") val menuId: Long = 0,
    @SerializedName("nama_menu") val namaMenu: String = "",
    val kategori: String = "",
    @SerializedName("jumlah_produksi") val jumlahProduksi: Int = 0,
    val satuan: String = "porsi",
    val keterangan: String = ""
)

data class OwnerInventoryData(
    val summary: OwnerInventorySummary = OwnerInventorySummary(),
    val items: List<OwnerBahanBakuItem> = emptyList()
)

data class OwnerInventorySummary(
    @SerializedName("total_bahan_baku") val totalBahanBaku: Int = 0,
    @SerializedName("jumlah_stok_minimum") val jumlahStokMinimum: Int = 0,
    @SerializedName("jumlah_hampir_minimum") val jumlahHampirMinimum: Int = 0,
    @SerializedName("jumlah_normal") val jumlahNormal: Int = 0,
    @SerializedName("batas_minimum") val batasMinimum: Double = 10.0
)

data class OwnerBahanBakuItem(
    val id: Long = 0,
    @SerializedName("nama_bahan") val namaBahan: String = "",
    val satuan: String = "",
    val stok: Double = 0.0,
    @SerializedName("batas_minimum") val batasMinimum: Double = 10.0,
    @SerializedName("status_kode") val statusKode: String = "normal",
    @SerializedName("status_label") val statusLabel: String = "Normal"
)

data class OwnerStockMovementsData(
    val periode: OwnerPeriodeInfo = OwnerPeriodeInfo(),
    val summary: OwnerStockMovementsSummary = OwnerStockMovementsSummary(),
    val items: List<OwnerStockMovementItem> = emptyList()
)

data class OwnerStockMovementsSummary(
    @SerializedName("total_aktivitas") val totalAktivitas: Int = 0,
    @SerializedName("total_masuk") val totalMasuk: Double = 0.0,
    @SerializedName("total_keluar") val totalKeluar: Double = 0.0
)

data class OwnerStockMovementItem(
    val id: Long = 0,
    val tanggal: String = "",
    @SerializedName("bahan_baku_id") val bahanBakuId: Long = 0,
    @SerializedName("nama_bahan") val namaBahan: String = "",
    val satuan: String = "",
    val tipe: String = "",
    val jumlah: Double = 0.0,
    val keterangan: String = ""
)

data class OwnerMinStockData(
    @SerializedName("batas_minimum") val batasMinimum: Double = 10.0,
    @SerializedName("total_minimum") val totalMinimum: Int = 0,
    @SerializedName("total_hampir_minimum") val totalHampirMinimum: Int = 0,
    val items: List<OwnerBahanBakuItem> = emptyList()
)

// ==================== PENJUALAN ====================

data class OwnerSalesSummaryData(
    val periode: OwnerPeriodeInfo = OwnerPeriodeInfo(),
    val summary: OwnerSalesSummaryNumbers = OwnerSalesSummaryNumbers()
)

data class OwnerSalesSummaryNumbers(
    @SerializedName("total_penjualan_online") val totalPenjualanOnline: Double = 0.0,
    @SerializedName("total_penjualan_offline") val totalPenjualanOffline: Double = 0.0,
    @SerializedName("jumlah_transaksi_online") val jumlahTransaksiOnline: Int = 0,
    @SerializedName("jumlah_transaksi_offline") val jumlahTransaksiOffline: Int = 0,
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerializedName("total_keseluruhan") val totalKeseluruhan: Double = 0.0
)

data class OwnerTransactionsData(
    val periode: OwnerPeriodeInfo = OwnerPeriodeInfo(),
    @SerializedName("total_records") val totalRecords: Int = 0,
    val items: List<OwnerTransactionItem> = emptyList()
)

data class OwnerTransactionItem(
    val id: Long = 0,
    @SerializedName("nomor_transaksi") val nomorTransaksi: String = "",
    val tanggal: String = "",
    @SerializedName("tipe_penjualan") val tipePenjualan: String = "",
    @SerializedName("jenis_label") val jenisLabel: String = "",
    val channel: String? = null,
    @SerializedName("channel_label") val channelLabel: String = "",
    @SerializedName("metode_pembayaran") val metodePembayaran: String = "",
    @SerializedName("total_harga") val totalHarga: Double = 0.0,
    val status: String = "",
    val catatan: String? = null,
    val kasir: String = "-",
    val items: List<OwnerTransactionDetailLine> = emptyList()
)

data class OwnerTransactionDetailLine(
    @SerializedName("menu_id") val menuId: Long = 0,
    @SerializedName("nama_menu") val namaMenu: String = "",
    val jumlah: Int = 0,
    val subtotal: Double = 0.0
)

data class OwnerSalesProductsData(
    val periode: OwnerPeriodeInfo = OwnerPeriodeInfo(),
    @SerializedName("total_qty") val totalQty: Int = 0,
    @SerializedName("total_nilai") val totalNilai: Double = 0.0,
    val items: List<OwnerSoldProductItem> = emptyList()
)

data class OwnerSoldProductItem(
    @SerializedName("menu_id") val menuId: Long = 0,
    @SerializedName("nama_menu") val namaMenu: String = "",
    val kategori: String = "",
    @SerializedName("jumlah_terjual") val jumlahTerjual: Int = 0,
    @SerializedName("total_penjualan") val totalPenjualan: Double = 0.0
)

// ==================== KEUANGAN ====================

data class OwnerFinanceSummaryData(
    val periode: OwnerPeriodeInfo = OwnerPeriodeInfo(),
    val summary: FinanceSummaryNumbers = FinanceSummaryNumbers()
)

data class OwnerFinanceIncomeData(
    val periode: OwnerPeriodeInfo = OwnerPeriodeInfo(),
    @SerializedName("total_pemasukan") val totalPemasukan: Double = 0.0,
    val items: List<OwnerIncomeItem> = emptyList()
)

data class OwnerIncomeItem(
    val id: Long = 0,
    @SerializedName("nomor_transaksi") val nomorTransaksi: String = "",
    val tanggal: String = "",
    val sumber: String = "",
    @SerializedName("metode_pembayaran") val metodePembayaran: String = "",
    val nominal: Double = 0.0
)

data class OwnerFinanceExpensesData(
    val periode: OwnerPeriodeInfo = OwnerPeriodeInfo(),
    @SerializedName("total_pengeluaran") val totalPengeluaran: Double = 0.0,
    val items: List<OwnerExpenseItem> = emptyList()
)

data class OwnerExpenseItem(
    val id: Long = 0,
    val tanggal: String = "",
    val kategori: String = "",
    val keterangan: String = "",
    val nominal: Double = 0.0,
    @SerializedName("dicatat_oleh") val dicatatOleh: String = "-",
    @SerializedName("bukti_url") val buktiUrl: String? = null
)

// ==================== PROFIL & EXPORT ====================

data class OwnerProfileData(
    val id: Long = 0,
    val name: String = "",
    val email: String = "",
    val role: String = "owner",
    @SerializedName("role_label") val roleLabel: String = "Owner (Read-Only)",
    @SerializedName("created_at") val createdAt: String? = null
)

data class OwnerExportResult(
    val filename: String,
    val filePath: String,
    val mimeType: String
)
