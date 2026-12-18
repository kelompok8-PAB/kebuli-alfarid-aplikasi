package com.kebulalfarid.management.ui.penjualan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.data.model.Transaksi
import com.kebulalfarid.management.databinding.ItemPenjualanBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

class PenjualanAdapter(
    private var items: List<Transaksi> = emptyList()
) : RecyclerView.Adapter<PenjualanAdapter.PenjualanViewHolder>() {

    fun submitList(newItems: List<Transaksi>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PenjualanViewHolder {
        val binding = ItemPenjualanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PenjualanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PenjualanViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class PenjualanViewHolder(
        private val binding: ItemPenjualanBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(transaksi: Transaksi) {
            binding.tvTanggalPenjualan.text = formatTanggal(transaksi.tanggal)
            // Prioritaskan channel online (gofood/grabfood/shopeefood), fallback ke tipe penjualan
            val channelLabel = transaksi.channel?.takeIf { it.isNotBlank() } ?: transaksi.tipePenjualan
            binding.tvChannelPenjualan.text = labelChannel(channelLabel)
            val catatanText = transaksi.catatan?.takeIf { it.isNotBlank() }
            binding.tvMetodePenjualan.text = if (catatanText != null) {
                "Pembayaran: ${transaksi.metodePembayaran} • Catatan: $catatanText"
            } else {
                "Pembayaran: ${transaksi.metodePembayaran}"
            }
            binding.tvTotalPenjualanItem.text = formatRupiah(transaksi.totalHarga)

            val menuDibeli = transaksi.details
                ?.takeIf { it.isNotEmpty() }
                ?.joinToString(separator = "\n") { detail ->
                    val namaMenu = detail.menu?.namaMenu ?: "Menu #${detail.menuId}"
                    val subtotal = formatRupiah(detail.subtotal)
                    "• $namaMenu × ${detail.jumlah} = $subtotal"
                }
                ?: "-"

            binding.tvMenuDibeli.text = menuDibeli
        }

        private fun labelChannel(tipe: String): String = when (tipe.lowercase()) {
            "offline" -> "OFFLINE"
            "online" -> "ONLINE"
            "gofood" -> "GOFOOD"
            "grabfood" -> "GRABFOOD"
            "shopeefood" -> "SHOPEEFOOD"
            else -> tipe.uppercase()
        }

        private fun formatTanggal(tanggal: String?): String {
            if (tanggal.isNullOrBlank()) return "-"
            return try {
                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggal.substringBefore("T"))
                if (parsed != null) {
                    SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(parsed)
                } else {
                    tanggal
                }
            } catch (e: Exception) {
                tanggal
            }
        }

        private fun formatRupiah(value: Double): String {
            val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
            return "Rp ${format.format(value)}"
        }
    }
}
