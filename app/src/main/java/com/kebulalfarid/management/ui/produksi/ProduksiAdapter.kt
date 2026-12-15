package com.kebulalfarid.management.ui.produksi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.data.model.Produksi
import com.kebulalfarid.management.databinding.ItemProduksiRowBinding

class ProduksiAdapter(private var list: List<Produksi>) : RecyclerView.Adapter<ProduksiAdapter.ViewHolder>() {

    fun updateData(newList: List<Produksi>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemProduksiRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProduksiRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvMenuName.text = "Menu ID: ${item.menuId}"
        holder.binding.tvJumlah.text = "Jumlah: ${item.jumlahProduksi}"
        holder.binding.tvTanggal.text = item.tanggal
        holder.binding.tvKeterangan.text = "Keterangan: Produksi Harian"
    }

    override fun getItemCount() = list.size
}
