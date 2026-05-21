package com.example.productsStore.data.local

import com.example.productsStore.data.local.entity.ProductDetailEntity
import com.example.productsStore.domain.model.ProductDetail

fun ProductDetailEntity.toDomain(): ProductDetail = ProductDetail(
    id = id,
    title = title,
    description = description,
    rating = rating,
    price = price,
    weight = weight,
    availabilityStatus = availabilityStatus,
    warrantyInformation = warrantyInformation,
    imageUrl = imageUrl,
)

fun ProductDetail.toEntity(cachedAt: Long): ProductDetailEntity = ProductDetailEntity(
    id = id,
    title = title,
    description = description,
    rating = rating,
    price = price,
    weight = weight,
    availabilityStatus = availabilityStatus,
    warrantyInformation = warrantyInformation,
    imageUrl = imageUrl,
    cachedAt = cachedAt,
)
