package com.example.productsStore.data.mapper

import com.example.productsStore.TestFixtures
import com.example.productsStore.data.local.toDomain
import com.example.productsStore.data.local.toEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductDetailFullMapperTest {

    @Test
    fun `detail dto maps to domain then entity`() {
        val dto = TestFixtures.productDetailDto()
        val cachedAt = TestFixtures.NOW_MS

        val domain = dto.toDomain()
        val entity = domain.toEntity(cachedAt)

        assertEquals(dto.id, entity.id)
        assertEquals(dto.title, entity.title)
        assertEquals(dto.description, entity.description)
        assertEquals(dto.thumbnail, entity.imageUrl)
        assertEquals(cachedAt, entity.cachedAt)
    }

    @Test
    fun `entity maps back to domain after dto chain`() {
        val dto = TestFixtures.productDetailDto()
        val entity = dto.toDomain().toEntity(TestFixtures.NOW_MS)

        val domain = entity.toDomain()

        assertEquals(dto.id, domain.id)
        assertEquals(dto.title, domain.title)
        assertEquals(dto.rating, domain.rating, 0.0)
        assertEquals(dto.thumbnail, domain.imageUrl)
    }
}
