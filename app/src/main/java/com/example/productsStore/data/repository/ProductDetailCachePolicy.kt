package com.example.productsStore.data.repository

object ProductDetailCachePolicy {
    const val TTL_MS = 24L * 60 * 60 * 1000

    fun isFresh(cachedAt: Long): Boolean =
        System.currentTimeMillis() - cachedAt < TTL_MS
}
