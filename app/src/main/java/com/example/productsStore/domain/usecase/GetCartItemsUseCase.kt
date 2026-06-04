package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.repository.CartRepository

class GetCartItemsUseCase(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(): List<CartItem> = cartRepository.getCartItems()
}
