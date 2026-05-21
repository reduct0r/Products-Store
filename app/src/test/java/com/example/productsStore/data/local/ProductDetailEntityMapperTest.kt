package com.example.productsStore.data.local

import com.example.productsStore.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductDetailEntityMapperTest {

    @Test
    fun `entity maps to domain`() {
        val entity = TestFixtures.productDetailEntity()

        val domain = entity.toDomain()

        assertEquals(entity.id, domain.id)
        assertEquals(entity.title, domain.title)
        assertEquals(entity.description, domain.description)
        assertEquals(entity.rating, domain.rating, 0.0)
        assertEquals(entity.price, domain.price, 0.0)
        assertEquals(entity.weight, domain.weight)
        assertEquals(entity.availabilityStatus, domain.availabilityStatus)
        assertEquals(entity.warrantyInformation, domain.warrantyInformation)
        assertEquals(entity.imageUrl, domain.imageUrl)
    }

    @Test
    fun `domain maps to entity with cached timestamp`() {
        val domain = TestFixtures.productDetail()
        val cachedAt = TestFixtures.NOW_MS

        val entity = domain.toEntity(cachedAt)

        assertEquals(domain.id, entity.id)
        assertEquals(domain.title, entity.title)
        assertEquals(domain.imageUrl, entity.imageUrl)
        assertEquals(cachedAt, entity.cachedAt)
    }

    @Test
    fun `entity to domain to entity round trip preserves product fields`() {
        val original = TestFixtures.productDetailEntity(cachedAt = TestFixtures.freshCachedAt())
        val cachedAt = TestFixtures.NOW_MS

        val roundTrip = original.toDomain().toEntity(cachedAt)

        assertEquals(original.id, roundTrip.id)
        assertEquals(original.title, roundTrip.title)
        assertEquals(original.imageUrl, roundTrip.imageUrl)
        assertEquals(cachedAt, roundTrip.cachedAt)
    }
}
