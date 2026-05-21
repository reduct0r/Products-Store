package com.example.productsStore.data.local

import com.example.productsStore.data.local.entity.CartItemEntity
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.model.ProductDetail

fun CartItemEntity.toDomain(): CartItem = CartItem(
    productId = productId,
    title = title,
    price = price,
    imageUrl = imageUrl,
    quantity = quantity,
)

fun ProductDetail.toCartEntity(quantity: Int): CartItemEntity = CartItemEntity(
    productId = id,
    title = title,
    price = price,
    imageUrl = imageUrl,
    quantity = quantity,
)
