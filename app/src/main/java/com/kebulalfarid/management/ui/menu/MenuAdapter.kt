package com.kebulalfarid.management.ui.menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.data.model.Menu
import com.kebulalfarid.management.databinding.ItemMenuRowBinding

class MenuAdapter(
    private var list: List<Menu>,
    private val onEdit: (Menu) -> Unit,
    private val onDelete: (Menu) -> Unit
) : RecyclerView.Adapter<MenuAdapter.ViewHolder>() {

    fun updateData(newList: List<Menu>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemMenuRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMenuRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvNamaMenu.text = item.namaMenu
        holder.binding.tvHarga.text = "Rp ${item.harga}"
        holder.binding.tvKategori.text = "Kategori: ${item.kategori}"

        holder.binding.btnEdit.setOnClickListener { onEdit(item) }
        holder.binding.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount() = list.size
}
