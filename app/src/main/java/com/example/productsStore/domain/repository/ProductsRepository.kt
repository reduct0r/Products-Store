package com.example.productsStore.domain.repository

import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.domain.model.ProductsPage

interface ProductsRepository {
    suspend fun getProductsPage(skip: Int, limit: Int): ProductsPage
    suspend fun getProductById(id: Int): ProductDetail
}
