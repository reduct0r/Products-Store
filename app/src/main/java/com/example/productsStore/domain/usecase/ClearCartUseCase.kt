package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.repository.CartRepository

class ClearCartUseCase(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke() {
        cartRepository.clearCart()
    }
}
