package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow

class ObserveCartUseCase(
    private val cartRepository: CartRepository,
) {
    operator fun invoke(): Flow<List<CartItem>> = cartRepository.observeCart()
}
