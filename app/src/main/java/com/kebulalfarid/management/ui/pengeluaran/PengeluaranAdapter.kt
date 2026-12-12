package com.kebulalfarid.management.ui.pengeluaran

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.data.model.Pengeluaran
import com.kebulalfarid.management.databinding.ItemPengeluaranRowBinding
import java.text.NumberFormat
import java.util.Locale

class PengeluaranAdapter(
    private var list: List<Pengeluaran>,
    private val onViewBukti: (String) -> Unit
) : RecyclerView.Adapter<PengeluaranAdapter.ViewHolder>() {

    fun updateData(newList: List<Pengeluaran>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPengeluaranRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvRowKategori.text = item.kategori ?: "Pengeluaran"
        holder.binding.tvRowKeterangan.text = item.keterangan
        holder.binding.tvRowTanggal.text = item.tanggal

        val rupiah = NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.jumlah)
        holder.binding.tvRowJumlah.text = "Rp $rupiah (-)"

        if (!item.buktiUrl.isNullOrBlank()) {
            holder.binding.btnViewBukti.visibility = View.VISIBLE
            holder.binding.btnViewBukti.setOnClickListener { onViewBukti(item.buktiUrl!!) }
        } else {
            holder.binding.btnViewBukti.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = list.size

    class ViewHolder(val binding: ItemPengeluaranRowBinding) : RecyclerView.ViewHolder(binding.root)
}
