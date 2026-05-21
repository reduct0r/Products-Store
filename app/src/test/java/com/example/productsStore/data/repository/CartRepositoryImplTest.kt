package com.example.productsStore.data.repository

import com.example.productsStore.TestFixtures
import com.example.productsStore.data.local.dao.CartDao
import com.example.productsStore.data.local.entity.CartItemEntity
import com.example.productsStore.data.local.toCartEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CartRepositoryImplTest {

    private val cartDao: CartDao = mockk(relaxed = true)
    private lateinit var repository: CartRepositoryImpl

    @Before
    fun setUp() {
        repository = CartRepositoryImpl(cartDao)
    }

    @Test
    fun `first add creates new record with quantity 1`() = runTest {
        val product = TestFixtures.productDetail()
        coEvery { cartDao.getByProductId(product.id) } returns null

        val entitySlot = slot<CartItemEntity>()
        coEvery { cartDao.upsert(capture(entitySlot)) } returns Unit

        repository.addToCart(product)

        assertEquals(1, entitySlot.captured.quantity)
        assertEquals(product.id, entitySlot.captured.productId)
        assertEquals(product.title, entitySlot.captured.title)
    }

    @Test
    fun `second add increments quantity without duplicate`() = runTest {
        val product = TestFixtures.productDetail()
        val existing = product.toCartEntity(quantity = 2)
        coEvery { cartDao.getByProductId(product.id) } returns existing

        val entitySlot = slot<CartItemEntity>()
        coEvery { cartDao.upsert(capture(entitySlot)) } returns Unit

        repository.addToCart(product)

        assertEquals(3, entitySlot.captured.quantity)
        assertEquals(existing.productId, entitySlot.captured.productId)
        coVerify(exactly = 1) { cartDao.getByProductId(product.id) }
        coVerify(exactly = 1) { cartDao.upsert(any()) }
    }

    @Test
    fun `adding different products upserts each separately`() = runTest {
        val productA = TestFixtures.productDetail(id = 1, imageUrl = "a")
        val productB = TestFixtures.productDetail(id = 2, imageUrl = "b")
        coEvery { cartDao.getByProductId(1) } returns null
        coEvery { cartDao.getByProductId(2) } returns null

        repository.addToCart(productA)
        repository.addToCart(productB)

        coVerify { cartDao.upsert(productA.toCartEntity(quantity = 1)) }
        coVerify { cartDao.upsert(productB.toCartEntity(quantity = 1)) }
    }

    @Test
    fun `clear cart clears all items`() = runTest {
        repository.clearCart()

        coVerify(exactly = 1) { cartDao.clearAll() }
    }
}
