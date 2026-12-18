package com.kebulalfarid.management.ui.penjualan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kebulalfarid.management.databinding.ItemCartBinding
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private val items: MutableList<CartItem>,
    private val onQtyChanged: () -> Unit = {},
    private val onItemRemoved: () -> Unit = {}
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class CartViewHolder(
        private val binding: ItemCartBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem) {
            binding.tvCartMenuName.text = item.namaMenu
            binding.tvCartHargaSatuan.text = "${formatRupiah(item.hargaSatuan)} / pcs"
            binding.tvCartQty.text = item.qty.toString()
            binding.tvCartSubtotal.text = formatRupiah(item.subtotal)

            binding.btnCartPlus.setOnClickListener {
                item.qty += 1
                notifyItemChanged(adapterPosition)
                onQtyChanged()
            }

            binding.btnCartMinus.setOnClickListener {
                if (item.qty > 1) {
                    item.qty -= 1
                    notifyItemChanged(adapterPosition)
                    onQtyChanged()
                }
            }

            binding.btnCartDelete.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    items.removeAt(pos)
                    notifyItemRemoved(pos)
                    notifyItemRangeChanged(pos, items.size)
                    onItemRemoved()
                }
            }
        }

        private fun formatRupiah(value: Double): String {
            val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
            return "Rp ${format.format(value)}"
        }
    }
}
