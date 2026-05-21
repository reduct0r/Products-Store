package com.example.productsStore.ui.cart

import com.example.productsStore.domain.model.CartItem

data class CartItemUi(
    val productId: Int,
    val title: String,
    val price: Double,
    val imageUrl: String,
    val quantity: Int,
)

fun CartItem.toUi(): CartItemUi = CartItemUi(
    productId = productId,
    title = title,
    price = price,
    imageUrl = imageUrl,
    quantity = quantity,
)
