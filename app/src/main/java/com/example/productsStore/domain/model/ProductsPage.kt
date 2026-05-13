package com.example.productsStore.domain.model

data class ProductsPage(
    val items: List<ProductSummary>,
    val total: Int,
)
