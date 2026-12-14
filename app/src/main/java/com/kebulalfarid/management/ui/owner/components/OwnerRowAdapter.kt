package com.kebulalfarid.management.ui.owner.components

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.R
import com.kebulalfarid.management.databinding.ItemOwnerListRowBinding

data class OwnerRowItem(
    val category: String,
    val title: String,
    val subtitle: String,
    val value: String,
    val valueColorRes: Int = R.color.text_primary,
    val badgeText: String? = null,
    val badgeTextColorRes: Int = R.color.primary_dark,
    val badgeBgColorRes: Int = R.color.secondary_container,
    val onClick: (() -> Unit)? = null
)

class OwnerRowAdapter : RecyclerView.Adapter<OwnerRowAdapter.RowViewHolder>() {

    private var items: List<OwnerRowItem> = emptyList()

    fun submitList(newItems: List<OwnerRowItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder {
        val binding = ItemOwnerListRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RowViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RowViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class RowViewHolder(
        private val binding: ItemOwnerListRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: OwnerRowItem) {
            val ctx = binding.root.context
            binding.tvOwnerRowCategory.text = item.category
            binding.tvOwnerRowTitle.text = item.title
            binding.tvOwnerRowSubtitle.text = item.subtitle
            binding.tvOwnerRowValue.text = item.value
            binding.tvOwnerRowValue.setTextColor(ContextCompat.getColor(ctx, item.valueColorRes))

            if (!item.badgeText.isNullOrBlank()) {
                binding.tvOwnerRowBadge.visibility = View.VISIBLE
                binding.tvOwnerRowBadge.text = item.badgeText
                binding.tvOwnerRowBadge.setTextColor(ContextCompat.getColor(ctx, item.badgeTextColorRes))
                binding.tvOwnerRowBadge.setBackgroundColor(ContextCompat.getColor(ctx, item.badgeBgColorRes))
            } else {
                binding.tvOwnerRowBadge.visibility = View.GONE
            }

            if (item.onClick != null) {
                binding.cardOwnerRow.setOnClickListener { item.onClick.invoke() }
            } else {
                binding.cardOwnerRow.setOnClickListener(null)
            }
        }
    }
}
