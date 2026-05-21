package com.example.productsStore.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.productsStore.R
import com.example.productsStore.databinding.ItemCartBinding

class CartListAdapter(
    private val onItemClick: (Int) -> Unit,
) : ListAdapter<CartItemUi, CartListAdapter.ViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemCartBinding,
        private val onItemClick: (Int) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItemUi) {
            with(binding) {
                cartTitle.text = item.title
                cartPrice.text = root.context.getString(R.string.product_price_format, item.price)
                cartQuantity.text = root.context.getString(R.string.cart_quantity_format, item.quantity)
                if (item.imageUrl.isBlank()) {
                    cartImage.setImageResource(R.drawable.outline_book_24)
                } else {
                    Glide.with(cartImage)
                        .load(item.imageUrl)
                        .centerCrop()
                        .placeholder(R.drawable.outline_book_24)
                        .error(R.drawable.outline_book_24)
                        .into(cartImage)
                }
                root.setOnClickListener { onItemClick(item.productId) }
            }
        }
    }

    private object Diff : DiffUtil.ItemCallback<CartItemUi>() {
        override fun areItemsTheSame(a: CartItemUi, b: CartItemUi): Boolean = a.productId == b.productId
        override fun areContentsTheSame(a: CartItemUi, b: CartItemUi): Boolean = a == b
    }
}
