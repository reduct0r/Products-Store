package com.example.productsStore.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProductsPageDto(
    val products: List<ProductSummaryDto>,
    val total: Int,
    val skip: Int,
    val limit: Int,
)

data class ProductSummaryDto(
    val id: Int,
    val title: String,
    val price: Double,
    @SerializedName("brand")
    val brand: String?,
)

data class ProductDetailDto(
    val id: Int,
    val title: String,
    val description: String,
    val rating: Double,
    val price: Double,
    val weight: Int,
    val availabilityStatus: String,
    val warrantyInformation: String,
)
