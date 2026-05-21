package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.model.ProductDetailResult
import com.example.productsStore.domain.repository.ProductsRepository

class GetProductDetailUseCase(
    private val repository: ProductsRepository,
) {
    suspend operator fun invoke(id: Int): ProductDetailResult = repository.getProductById(id)
}
