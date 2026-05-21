package com.example.productsStore.di

import android.content.Context
import com.example.productsStore.data.repository.ProductsRepositoryImpl
import com.example.productsStore.domain.repository.ProductsRepository
import com.example.productsStore.domain.usecase.GetProductDetailUseCase
import com.example.productsStore.domain.usecase.GetProductsPageUseCase

object AppGraph {

    private lateinit var applicationContext: Context

    fun init(context: Context) {
        applicationContext = context.applicationContext
    }

    private val database by lazy { DatabaseModule.database(applicationContext) }

    private val productsRepository: ProductsRepository by lazy {
        ProductsRepositoryImpl(
            api = NetworkModule.api,
            productDetailDao = database.productDetailDao(),
        )
    }

    val getProductsPageUseCase: GetProductsPageUseCase by lazy {
        GetProductsPageUseCase(productsRepository)
    }

    val getProductDetailUseCase: GetProductDetailUseCase by lazy {
        GetProductDetailUseCase(productsRepository)
    }
}
