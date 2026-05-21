package com.example.productsStore.data.repository

import com.example.productsStore.TestFixtures
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductDetailCachePolicyTest {

    @Test
    fun `cache within 24 hours is fresh`() {
        val now = TestFixtures.NOW_MS
        val cachedAt = TestFixtures.freshCachedAt(now)

        assertTrue(ProductDetailCachePolicy.isFresh(cachedAt, now))
    }

    @Test
    fun `cache older than 24 hours is not fresh`() {
        val now = TestFixtures.NOW_MS
        val cachedAt = TestFixtures.staleCachedAt(now)

        assertFalse(ProductDetailCachePolicy.isFresh(cachedAt, now))
    }
}
