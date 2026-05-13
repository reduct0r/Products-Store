package com.example.productsstore.domain.model

data class ProductSummary(
    val id: Int,
    val title: String,
    val price: Double,
    val brand: String?,
)
