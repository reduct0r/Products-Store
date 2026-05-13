package com.example.productsstore.domain.repository

import com.example.productsstore.domain.model.ProductDetail
import com.example.productsstore.domain.model.ProductsPage

interface ProductsRepository {
    suspend fun getProductsPage(skip: Int, limit: Int): ProductsPage
    suspend fun getProductById(id: Int): ProductDetail
}
