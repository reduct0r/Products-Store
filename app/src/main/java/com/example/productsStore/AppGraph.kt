package com.example.productsStore

import com.example.productsStore.data.NetworkModule
import com.example.productsStore.data.repository.ProductsRepositoryImpl
import com.example.productsStore.domain.repository.ProductsRepository
import com.example.productsStore.domain.usecase.GetProductDetailUseCase
import com.example.productsStore.domain.usecase.GetProductsPageUseCase

/**
 * Простая композиция зависимостей без DI-фреймворка: domain ← data.
 */
object AppGraph {

    private val productsRepository: ProductsRepository by lazy {
        ProductsRepositoryImpl(NetworkModule.api)
    }

    val getProductsPageUseCase: GetProductsPageUseCase by lazy {
        GetProductsPageUseCase(productsRepository)
    }

    val getProductDetailUseCase: GetProductDetailUseCase by lazy {
        GetProductDetailUseCase(productsRepository)
    }
}
