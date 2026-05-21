package com.example.productsStore.ui.cart

data class CartState(
    val items: List<CartItemUi> = emptyList(),
) {
    val showClearButton: Boolean get() = items.isNotEmpty()
    val isEmpty: Boolean get() = items.isEmpty()
}
