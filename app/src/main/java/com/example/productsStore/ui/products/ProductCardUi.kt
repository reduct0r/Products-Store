package com.example.productsstore.ui.products

import com.example.productsstore.data.remote.dto.ProductSummaryDto

data class ProductCardUi(
    val id: Int,
    val title: String,
    val price: Double,
    val brand: String,
)

fun ProductSummaryDto.toCardUi(): ProductCardUi = ProductCardUi(
    id = id,
    title = title,
    price = price,
    brand = brand?.takeIf { it.isNotBlank() } ?: "—",
)
