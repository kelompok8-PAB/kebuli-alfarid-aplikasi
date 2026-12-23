package com.kebulalfarid.management.ui.bahanbaku

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.data.model.BahanBaku
import com.kebulalfarid.management.databinding.ItemBahanBakuRowBinding

class BahanBakuAdapter(
    private var list: List<BahanBaku>,
    private val onEdit: (BahanBaku) -> Unit,
    private val onDelete: (BahanBaku) -> Unit
) : RecyclerView.Adapter<BahanBakuAdapter.ViewHolder>() {

    fun updateData(newList: List<BahanBaku>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemBahanBakuRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBahanBakuRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        val minStok = item.stokMinimum

        holder.binding.tvNamaBahan.text = item.namaBahan
        holder.binding.tvStok.text = "Stok: ${item.stok} ${item.satuan}"

        if (item.stok <= minStok) {
            holder.binding.tvStokMinimum.text = "PERINGATAN: Stok di bawah/mencapai minimum ($minStok)!"
            holder.binding.tvStokMinimum.setTextColor(Color.RED)
        } else {
            holder.binding.tvStokMinimum.text = "Stok Min: $minStok (Aman)"
            holder.binding.tvStokMinimum.setTextColor(Color.GRAY)
        }

        holder.binding.btnEdit.setOnClickListener { onEdit(item) }
        holder.binding.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount() = list.size
}
