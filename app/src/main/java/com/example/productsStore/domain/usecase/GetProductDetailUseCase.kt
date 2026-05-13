package com.example.productsstore.domain.usecase

import com.example.productsstore.domain.model.ProductDetail
import com.example.productsstore.domain.repository.ProductsRepository

class GetProductDetailUseCase(
    private val repository: ProductsRepository,
) {
    suspend operator fun invoke(id: Int): ProductDetail = repository.getProductById(id)
}
