package com.example.productsStore

import com.example.productsStore.data.local.entity.CartItemEntity
import com.example.productsStore.data.local.entity.ProductDetailEntity
import com.example.productsStore.data.remote.dto.ProductDetailDto
import com.example.productsStore.data.remote.dto.ProductSummaryDto
import com.example.productsStore.data.repository.ProductDetailCachePolicy
import com.example.productsStore.domain.model.ProductDetail

object TestFixtures {

    const val PRODUCT_ID = 42
    const val NOW_MS = 1_700_000_000_000L

    fun staleCachedAt(now: Long = NOW_MS): Long = now - ProductDetailCachePolicy.TTL_MS - 1

    fun freshCachedAt(now: Long = NOW_MS): Long = now - ProductDetailCachePolicy.TTL_MS + 60_000

    fun productDetailDto(
        id: Int = PRODUCT_ID,
        thumbnail: String? = "https://cdn.example/thumb.webp",
        images: List<String>? = listOf("https://cdn.example/1.webp"),
    ) = ProductDetailDto(
        id = id,
        title = "Test product",
        description = "Description",
        rating = 4.5,
        price = 9.99,
        weight = 100,
        availabilityStatus = "In Stock",
        warrantyInformation = "1 year",
        thumbnail = thumbnail,
        images = images,
    )

    fun productSummaryDto(id: Int = 1) = ProductSummaryDto(
        id = id,
        title = "Summary $id",
        price = 1.0 + id,
        brand = "Brand",
    )

    fun productDetail(
        id: Int = PRODUCT_ID,
        imageUrl: String = "https://cdn.example/thumb.webp",
    ) = ProductDetail(
        id = id,
        title = "Test product",
        description = "Description",
        rating = 4.5,
        price = 9.99,
        weight = 100,
        availabilityStatus = "In Stock",
        warrantyInformation = "1 year",
        imageUrl = imageUrl,
    )

    fun productDetailEntity(
        id: Int = PRODUCT_ID,
        cachedAt: Long = freshCachedAt(),
        title: String = "Cached product",
        imageUrl: String = "https://cdn.example/cached.webp",
    ) = ProductDetailEntity(
        id = id,
        title = title,
        description = "Cached description",
        rating = 3.0,
        price = 5.0,
        weight = 50,
        availabilityStatus = "Low Stock",
        warrantyInformation = "30 days",
        imageUrl = imageUrl,
        cachedAt = cachedAt,
    )

    fun cartItemEntity(
        productId: Int = PRODUCT_ID,
        quantity: Int = 1,
        title: String = "Cart item $productId",
    ) = CartItemEntity(
        productId = productId,
        title = title,
        price = 10.0,
        imageUrl = "https://cdn.example/cart.webp",
        quantity = quantity,
    )
}
