package com.example.productsStore.data.local

import com.example.productsStore.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Test

class CartItemEntityMapperTest {

    @Test
    fun `entity maps to domain`() {
        val entity = TestFixtures.cartItemEntity(productId = 7, quantity = 3)

        val domain = entity.toDomain()

        assertEquals(entity.productId, domain.productId)
        assertEquals(entity.title, domain.title)
        assertEquals(entity.price, domain.price, 0.0)
        assertEquals(entity.imageUrl, domain.imageUrl)
        assertEquals(entity.quantity, domain.quantity)
    }

    @Test
    fun `product detail maps to cart entity`() {
        val product = TestFixtures.productDetail(id = 9)

        val entity = product.toCartEntity(quantity = 2)

        assertEquals(product.id, entity.productId)
        assertEquals(product.title, entity.title)
        assertEquals(product.price, entity.price, 0.0)
        assertEquals(product.imageUrl, entity.imageUrl)
        assertEquals(2, entity.quantity)
    }

    @Test
    fun `product detail to cart entity to domain round trip`() {
        val product = TestFixtures.productDetail()

        val domain = product.toCartEntity(quantity = 4).toDomain()

        assertEquals(product.id, domain.productId)
        assertEquals(product.title, domain.title)
        assertEquals(4, domain.quantity)
    }
}
