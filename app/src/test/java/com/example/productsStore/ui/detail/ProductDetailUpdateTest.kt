package com.example.productsStore.ui.detail

import com.example.productsStore.TestFixtures
import com.example.productsStore.ui.reduce
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProductDetailUpdateTest {

    private lateinit var update: ProductDetailUpdate

    private val product = TestFixtures.productDetail()

    @Before
    fun setUp() {
        update = ProductDetailUpdate()
    }

    @Test
    fun `loaded event shows product content`() {
        val next = update.reduce(
            ProductDetailState.Loading,
            ProductDetailInternalEvent.Loaded(product = product, isDataStale = false),
        )

        val content = next.state as ProductDetailState.Content
        assertEquals(product, content.product)
        assertFalse(content.isDataStale)
        assertTrue(next.commands.isEmpty())
        assertTrue(next.news.isEmpty())
    }

    @Test
    fun `loaded event with stale flag marks data as stale`() {
        val next = update.reduce(
            ProductDetailState.Loading,
            ProductDetailInternalEvent.Loaded(product = product, isDataStale = true),
        )

        val content = next.state as ProductDetailState.Content
        assertTrue(content.isDataStale)
    }

    @Test
    fun `load failed shows error state`() {
        val next = update.reduce(ProductDetailState.Loading, ProductDetailInternalEvent.LoadFailed)

        assertEquals(ProductDetailState.Error, next.state)
        assertTrue(next.news.isEmpty())
    }

    @Test
    fun `retry sets loading and reload command`() {
        val next = update.reduce(ProductDetailState.Error, ProductDetailIntent.Retry)

        assertEquals(ProductDetailState.Loading, next.state)
        assertEquals(listOf(ProductDetailCommand.Load), next.commands)
    }

    @Test
    fun `add to cart sends command with current product`() {
        val content = ProductDetailState.Content(product = product)

        val next = update.reduce(content, ProductDetailIntent.AddToCart)

        assertEquals(listOf(ProductDetailCommand.AddToCart(product)), next.commands)
        assertEquals(content, next.state)
        assertTrue(next.news.isEmpty())
    }

    @Test
    fun `add to cart completed emits notification effect`() {
        val content = ProductDetailState.Content(product = product)

        val next = update.reduce(content, ProductDetailInternalEvent.AddToCartCompleted)

        assertEquals(listOf(ProductDetailEffect.AddedToCart), next.news)
        assertEquals(content, next.state)
        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `add to cart on non content state does nothing`() {
        val next = update.reduce(ProductDetailState.Loading, ProductDetailIntent.AddToCart)

        assertEquals(ProductDetailState.Loading, next.state)
        assertTrue(next.commands.isEmpty())
        assertTrue(next.news.isEmpty())
    }
}
