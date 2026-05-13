package com.example.productsstore.ui.products

import com.example.productsstore.domain.model.ProductSummary

data class ProductCardUi(
    val id: Int,
    val title: String,
    val price: Double,
    val brand: String,
)

fun ProductSummary.toCardUi(): ProductCardUi = ProductCardUi(
    id = id,
    title = title,
    price = price,
    brand = brand?.takeIf { it.isNotBlank() } ?: "—",
)
