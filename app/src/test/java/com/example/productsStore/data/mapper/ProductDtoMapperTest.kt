package com.example.productsStore.data.mapper

import com.example.productsStore.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductDtoMapperTest {

    @Test
    fun `summary dto maps to domain`() {
        val dto = TestFixtures.productSummaryDto(id = 5)

        val domain = dto.toDomain()

        assertEquals(dto.id, domain.id)
        assertEquals(dto.title, domain.title)
        assertEquals(dto.price, domain.price, 0.0)
        assertEquals(dto.brand, domain.brand)
    }

    @Test
    fun `detail dto maps to domain using thumbnail`() {
        val dto = TestFixtures.productDetailDto(thumbnail = "https://thumb", images = listOf("https://img"))

        val domain = dto.toDomain()

        assertEquals("https://thumb", domain.imageUrl)
        assertEquals(dto.title, domain.title)
        assertEquals(dto.weight, domain.weight)
    }

    @Test
    fun `detail dto maps to domain using first image when thumbnail missing`() {
        val dto = TestFixtures.productDetailDto(thumbnail = null, images = listOf("https://first", "https://second"))

        val domain = dto.toDomain()

        assertEquals("https://first", domain.imageUrl)
    }

    @Test
    fun `detail dto maps to empty image url when no images`() {
        val dto = TestFixtures.productDetailDto(thumbnail = null, images = null)

        val domain = dto.toDomain()

        assertEquals("", domain.imageUrl)
    }
}
