package com.kebulalfarid.management.ui.stok

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.data.model.MutasiStok
import com.kebulalfarid.management.databinding.ItemMutasiStokRowBinding

class StokAdapter(private var list: List<MutasiStok>) : RecyclerView.Adapter<StokAdapter.ViewHolder>() {

    fun updateData(newList: List<MutasiStok>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemMutasiStokRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMutasiStokRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvBahanName.text = "Bahan ID: ${item.bahanBakuId}"
        holder.binding.tvTipe.text = item.tipe.uppercase()
        holder.binding.tvJumlahMutasi.text = "Jumlah: ${item.jumlah}"
        holder.binding.tvTanggalMutasi.text = item.tanggal
        holder.binding.tvKetMutasi.text = item.keterangan ?: "-"

        if (item.tipe.lowercase() == "masuk") {
            holder.binding.tvTipe.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
        } else {
            holder.binding.tvTipe.setTextColor(android.graphics.Color.RED)
        }
    }

    override fun getItemCount() = list.size
}
