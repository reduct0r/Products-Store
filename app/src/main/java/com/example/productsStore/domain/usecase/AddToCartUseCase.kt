package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.domain.repository.CartRepository

class AddToCartUseCase(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(product: ProductDetail) {
        cartRepository.addToCart(product)
    }
}
