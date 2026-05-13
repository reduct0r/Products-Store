package com.example.productsstore

import com.example.productsstore.data.NetworkModule
import com.example.productsstore.data.repository.ProductsRepositoryImpl
import com.example.productsstore.domain.repository.ProductsRepository
import com.example.productsstore.domain.usecase.GetProductDetailUseCase
import com.example.productsstore.domain.usecase.GetProductsPageUseCase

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
