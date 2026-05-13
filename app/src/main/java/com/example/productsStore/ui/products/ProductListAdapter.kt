package com.example.productsstore.ui.products

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.productsstore.databinding.ItemProductBinding

class ProductListAdapter(
    private val onItemClick: (Int) -> Unit,
) : ListAdapter<ProductCardUi, ProductListAdapter.VH>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemProductBinding.inflate(inflater, parent, false)
        return VH(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        private val binding: ItemProductBinding,
        private val onItemClick: (Int) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ProductCardUi) {
            binding.productId.text = item.id.toString()
            binding.productTitle.text = item.title
            binding.productPrice.text = binding.root.context.getString(
                com.example.productsstore.R.string.product_price_format,
                item.price,
            )
            binding.productBrand.text = item.brand
            binding.root.setOnClickListener { onItemClick(item.id) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<ProductCardUi>() {
        override fun areItemsTheSame(a: ProductCardUi, b: ProductCardUi): Boolean = a.id == b.id
        override fun areContentsTheSame(a: ProductCardUi, b: ProductCardUi): Boolean = a == b
    }
}
