package com.example.productsStore.domain.model

data class ProductDetailResult(
    val product: ProductDetail,
    val isStale: Boolean,
)
