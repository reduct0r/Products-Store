package com.example.productsStore.data.repository

import com.example.productsStore.TestFixtures
import com.example.productsStore.data.local.dao.ProductDetailDao
import com.example.productsStore.data.local.toEntity
import com.example.productsStore.data.remote.ProductsApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class ProductsRepositoryImplTest {

    private val api: ProductsApiService = mockk()
    private val productDetailDao: ProductDetailDao = mockk(relaxed = true)
    private val now = TestFixtures.NOW_MS

    private lateinit var repository: ProductsRepositoryImpl

    @Before
    fun setUp() {
        repository = ProductsRepositoryImpl(
            api = api,
            productDetailDao = productDetailDao,
            nowMillis = { now },
        )
    }

    @Test
    fun `fresh cache returns db data without network`() = runTest {
        val cached = TestFixtures.productDetailEntity(cachedAt = TestFixtures.freshCachedAt(now))
        coEvery { productDetailDao.getById(TestFixtures.PRODUCT_ID) } returns cached

        val result = repository.getProductById(TestFixtures.PRODUCT_ID)

        assertEquals(cached.id, result.product.id)
        assertEquals(cached.title, result.product.title)
        assertFalse(result.isStale)
        coVerify(exactly = 0) { api.getProduct(any()) }
        coVerify(exactly = 0) { productDetailDao.upsert(any()) }
    }

    @Test
    fun `stale cache fetches network and updates db`() = runTest {
        val cached = TestFixtures.productDetailEntity(cachedAt = TestFixtures.staleCachedAt(now))
        val dto = TestFixtures.productDetailDto()
        coEvery { productDetailDao.getById(TestFixtures.PRODUCT_ID) } returns cached
        coEvery { api.getProduct(TestFixtures.PRODUCT_ID) } returns dto

        val entitySlot = slot<com.example.productsStore.data.local.entity.ProductDetailEntity>()
        coEvery { productDetailDao.upsert(capture(entitySlot)) } returns Unit

        val result = repository.getProductById(TestFixtures.PRODUCT_ID)

        assertEquals(dto.title, result.product.title)
        assertFalse(result.isStale)
        coVerify(exactly = 1) { api.getProduct(TestFixtures.PRODUCT_ID) }
        assertEquals(now, entitySlot.captured.cachedAt)
        assertEquals(dto.id, entitySlot.captured.id)
    }

    @Test
    fun `no cache fetches from network`() = runTest {
        val dto = TestFixtures.productDetailDto()
        coEvery { productDetailDao.getById(TestFixtures.PRODUCT_ID) } returns null
        coEvery { api.getProduct(TestFixtures.PRODUCT_ID) } returns dto

        val result = repository.getProductById(TestFixtures.PRODUCT_ID)

        assertEquals(dto.id, result.product.id)
        assertFalse(result.isStale)
        coVerify(exactly = 1) { api.getProduct(TestFixtures.PRODUCT_ID) }
        coVerify(exactly = 1) { productDetailDao.upsert(any()) }
    }

    @Test
    fun `network error with stale cache returns stale db data`() = runTest {
        val cached = TestFixtures.productDetailEntity(cachedAt = TestFixtures.staleCachedAt(now))
        coEvery { productDetailDao.getById(TestFixtures.PRODUCT_ID) } returns cached
        coEvery { api.getProduct(TestFixtures.PRODUCT_ID) } throws IOException("offline")

        val result = repository.getProductById(TestFixtures.PRODUCT_ID)

        assertTrue(result.isStale)
        assertEquals(cached.title, result.product.title)
        coVerify(exactly = 0) { productDetailDao.upsert(any()) }
    }

    @Test
    fun `network error without cache throws NetworkProductDetailException`() = runTest {
        coEvery { productDetailDao.getById(TestFixtures.PRODUCT_ID) } returns null
        coEvery { api.getProduct(TestFixtures.PRODUCT_ID) } throws IOException("offline")

        try {
            repository.getProductById(TestFixtures.PRODUCT_ID)
            error("Expected NetworkProductDetailException")
        } catch (e: NetworkProductDetailException) {
            // expected
        }

        coVerify(exactly = 0) { productDetailDao.upsert(any()) }
    }

    @Test
    fun `successful network response saves entity with current timestamp`() = runTest {
        val dto = TestFixtures.productDetailDto()
        coEvery { productDetailDao.getById(TestFixtures.PRODUCT_ID) } returns null
        coEvery { api.getProduct(TestFixtures.PRODUCT_ID) } returns dto

        val entitySlot = slot<com.example.productsStore.data.local.entity.ProductDetailEntity>()
        coEvery { productDetailDao.upsert(capture(entitySlot)) } returns Unit

        repository.getProductById(TestFixtures.PRODUCT_ID)

        assertEquals(now, entitySlot.captured.cachedAt)
        assertEquals(
            dto.thumbnail,
            entitySlot.captured.imageUrl,
        )
    }
}
