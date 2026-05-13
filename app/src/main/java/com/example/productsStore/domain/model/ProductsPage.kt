package com.example.productsstore.domain.model

data class ProductsPage(
    val items: List<ProductSummary>,
    val total: Int,
)
