package com.kebulalfarid.management.ui.stok

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.data.model.BahanBaku
import com.kebulalfarid.management.databinding.ItemStokOpnameRowBinding

class StokOpnameAdapter(
    private var list: List<BahanBaku>,
    private val onStokMasuk: (BahanBaku) -> Unit,
    private val onStokKeluar: (BahanBaku) -> Unit
) : RecyclerView.Adapter<StokOpnameAdapter.ViewHolder>() {

    fun updateData(newList: List<BahanBaku>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemStokOpnameRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStokOpnameRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvNamaBahan.text = item.namaBahan
        holder.binding.tvStokTerkini.text = "Sisa Stok: ${item.stok} ${item.satuan}"

        if (item.isStokMinimum) {
            holder.binding.tvStatusStok.text = "STOK MENIPIS"
            holder.binding.tvStatusStok.setTextColor(android.graphics.Color.RED)
        } else {
            holder.binding.tvStatusStok.text = "AMAN"
            holder.binding.tvStatusStok.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
        }

        holder.binding.btnQuickMasuk.setOnClickListener { onStokMasuk(item) }
        holder.binding.btnQuickKeluar.setOnClickListener { onStokKeluar(item) }
    }

    override fun getItemCount() = list.size
}
