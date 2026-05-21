package com.example.productsStore.domain.model

data class ProductDetail(
    val id: Int,
    val title: String,
    val description: String,
    val rating: Double,
    val price: Double,
    val weight: Int,
    val availabilityStatus: String,
    val warrantyInformation: String,
    val imageUrl: String,
)
