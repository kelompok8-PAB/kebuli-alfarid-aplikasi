package com.kebulalfarid.management.ui.stok

import android.graphics.Color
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
        val tipeStr = item.tipe.orEmpty()
        val satuanStr = item.satuan?.takeIf { it.isNotBlank() }?.let { " $it" } ?: ""
        holder.binding.tvBahanName.text = item.namaBahan?.takeIf { it.isNotBlank() } ?: "Bahan ID: ${item.bahanBakuId}"
        holder.binding.tvTipe.text = if (tipeStr.isNotBlank()) tipeStr.uppercase() else "-"
        holder.binding.tvJumlahMutasi.text = "Jumlah: ${item.jumlah}$satuanStr"
        holder.binding.tvTanggalMutasi.text = item.tanggal?.takeIf { it.isNotBlank() } ?: "-"
        holder.binding.tvKetMutasi.text = item.keterangan?.takeIf { it.isNotBlank() } ?: "-"

        if (tipeStr.lowercase() == "masuk") {
            holder.binding.tvTipe.setTextColor(Color.parseColor("#4CAF50"))
        } else {
            holder.binding.tvTipe.setTextColor(Color.RED)
        }
    }

    override fun getItemCount() = list.size
}
