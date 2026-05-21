package com.example.productsStore.ui.products

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.productsStore.R
import com.example.productsStore.databinding.ItemProductBinding

class ProductListAdapter(
    private val onItemClick: (Int) -> Unit,
) : ListAdapter<ProductCardUi, ProductListAdapter.ViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemProductBinding.inflate(inflater, parent, false)
        return ViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemProductBinding,
        private val onItemClick: (Int) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ProductCardUi) {
            with(binding) {
                productId.text = item.id.toString()
                productTitle.text = item.title
                productPrice.text = root.context.getString(
                    R.string.product_price_format,
                    item.price,
                )
                productBrand.text = item.brand
                    ?: root.context.getString(R.string.product_brand_empty)
                root.setOnClickListener { onItemClick(item.id) }
            }
        }
    }

    private object Diff : DiffUtil.ItemCallback<ProductCardUi>() {
        override fun areItemsTheSame(a: ProductCardUi, b: ProductCardUi): Boolean = a.id == b.id
        override fun areContentsTheSame(a: ProductCardUi, b: ProductCardUi): Boolean = a == b
    }
}
