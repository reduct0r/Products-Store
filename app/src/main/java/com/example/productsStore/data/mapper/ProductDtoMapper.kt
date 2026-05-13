package com.example.productsstore.data.mapper

import com.example.productsstore.data.remote.dto.ProductDetailDto
import com.example.productsstore.data.remote.dto.ProductSummaryDto
import com.example.productsstore.domain.model.ProductDetail
import com.example.productsstore.domain.model.ProductSummary

internal fun ProductSummaryDto.toDomain(): ProductSummary = ProductSummary(
    id = id,
    title = title,
    price = price,
    brand = brand,
)

internal fun ProductDetailDto.toDomain(): ProductDetail = ProductDetail(
    id = id,
    title = title,
    description = description,
    rating = rating,
    price = price,
    weight = weight,
    availabilityStatus = availabilityStatus,
    warrantyInformation = warrantyInformation,
)
