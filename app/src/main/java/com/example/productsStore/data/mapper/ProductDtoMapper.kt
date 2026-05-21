package com.example.productsStore.data.mapper

import com.example.productsStore.data.remote.dto.ProductDetailDto
import com.example.productsStore.data.remote.dto.ProductSummaryDto
import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.domain.model.ProductSummary

fun ProductSummaryDto.toDomain(): ProductSummary = ProductSummary(
    id = id,
    title = title,
    price = price,
    brand = brand,
)

fun ProductDetailDto.toDomain(): ProductDetail = ProductDetail(
    id = id,
    title = title,
    description = description,
    rating = rating,
    price = price,
    weight = weight,
    availabilityStatus = availabilityStatus,
    warrantyInformation = warrantyInformation,
    imageUrl = thumbnail?.takeIf { it.isNotBlank() }
        ?: images?.firstOrNull().orEmpty(),
)
