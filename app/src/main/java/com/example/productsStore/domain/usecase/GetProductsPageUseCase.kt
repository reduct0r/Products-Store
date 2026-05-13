package com.example.productsstore.domain.usecase

import com.example.productsstore.domain.model.ProductsPage
import com.example.productsstore.domain.repository.ProductsRepository

class GetProductsPageUseCase(
    private val repository: ProductsRepository,
) {
    suspend operator fun invoke(skip: Int, limit: Int): ProductsPage =
        repository.getProductsPage(skip = skip, limit = limit)
}
