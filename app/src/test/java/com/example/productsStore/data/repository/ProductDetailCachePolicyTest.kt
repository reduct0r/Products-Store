package com.example.productsStore.data.repository

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductDetailCachePolicyTest {

    @Test
    fun `cache within 24 hours is fresh`() {
        val cachedAt = System.currentTimeMillis() - 60_000

        assertTrue(ProductDetailCachePolicy.isFresh(cachedAt))
    }

    @Test
    fun `cache older than 24 hours is not fresh`() {
        val cachedAt = System.currentTimeMillis() - ProductDetailCachePolicy.TTL_MS - 1

        assertFalse(ProductDetailCachePolicy.isFresh(cachedAt))
    }
}
