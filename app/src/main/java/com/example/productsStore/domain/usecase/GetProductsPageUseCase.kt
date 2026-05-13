package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.model.ProductsPage
import com.example.productsStore.domain.repository.ProductsRepository

class GetProductsPageUseCase(
    private val repository: ProductsRepository,
) {
    suspend operator fun invoke(skip: Int, limit: Int): ProductsPage =
        repository.getProductsPage(skip = skip, limit = limit)
}
