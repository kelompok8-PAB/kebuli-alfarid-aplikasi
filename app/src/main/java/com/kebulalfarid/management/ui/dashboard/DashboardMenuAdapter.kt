package com.kebulalfarid.management.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.databinding.ItemDashboardMenuBinding

data class MenuItemData(
    val title: String,
    val subtitle: String,
    val iconResId: Int,
    val onClick: () -> Unit
)

class DashboardMenuAdapter(
    private val menuItems: List<MenuItemData>
) : RecyclerView.Adapter<DashboardMenuAdapter.MenuViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemDashboardMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(menuItems[position])
    }

    override fun getItemCount(): Int = menuItems.size

    inner class MenuViewHolder(private val binding: ItemDashboardMenuBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: MenuItemData) {
            binding.tvMenuTitle.text = item.title
            binding.tvMenuSubtitle.text = item.subtitle
            binding.ivMenuIcon.setImageResource(item.iconResId)
            binding.cardMenuItem.setOnClickListener { item.onClick() }
        }
    }
}
