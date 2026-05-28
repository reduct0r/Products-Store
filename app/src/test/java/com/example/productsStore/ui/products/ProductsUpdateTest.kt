package com.example.productsStore.ui.products

import com.example.productsStore.R
import com.example.productsStore.ui.UiText
import com.example.productsStore.ui.reduce
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProductsUpdateTest {

    private lateinit var update: ProductsUpdate

    private val pageSize = 20

    private val card1 = ProductCardUi(id = 1, title = "One", price = 10.0, brand = "A")
    private val card2 = ProductCardUi(id = 2, title = "Two", price = 20.0, brand = "B")

    @Before
    fun setUp() {
        update = ProductsUpdate()
    }

    @Test
    fun `first page loaded clears loading and shows items`() {
        val loading = ProductsListState(pageSize = pageSize, isLoading = true)

        val next = update.reduce(
            loading,
            ProductsInternalEvent.FirstPageLoaded(
                items = listOf(card1),
                total = 100,
                loadedCount = 1,
            ),
        )

        assertFalse(next.state!!.isLoading)
        assertNull(next.state!!.error)
        assertEquals(listOf(card1), next.state!!.items)
        assertEquals(100, next.state!!.totalOnServer)
        assertEquals(1, next.state!!.loadedCount)
        assertTrue(next.commands.isEmpty())
        assertTrue(next.news.isEmpty())
    }

    @Test
    fun `first page failed shows network error`() {
        val loading = ProductsListState(pageSize = pageSize, isLoading = true)

        val next = update.reduce(loading, ProductsInternalEvent.FirstPageFailed)

        assertFalse(next.state!!.isLoading)
        assertEquals(UiText.Resource(R.string.load_error), next.state!!.error)
        assertTrue(next.state!!.items.isEmpty())
    }

    @Test
    fun `more page loaded appends items`() {
        val loaded = ProductsListState(
            pageSize = pageSize,
            items = listOf(card1),
            totalOnServer = 100,
            loadedCount = 1,
        )

        val next = update.reduce(
            loaded,
            ProductsInternalEvent.MorePageLoaded(
                items = listOf(card2),
                addedCount = 1,
            ),
        )

        assertEquals(listOf(card1, card2), next.state!!.items)
        assertEquals(2, next.state!!.loadedCount)
        assertFalse(next.state!!.isLoadingMore)
        assertFalse(next.state!!.showFooterError)
    }

    @Test
    fun `more page failed shows footer error`() {
        val loadingMore = ProductsListState(
            pageSize = pageSize,
            items = listOf(card1),
            totalOnServer = 100,
            loadedCount = 1,
            isLoadingMore = true,
        )

        val next = update.reduce(loadingMore, ProductsInternalEvent.MorePageFailed)

        assertFalse(next.state!!.isLoadingMore)
        assertTrue(next.state!!.showFooterError)
    }

    @Test
    fun `retry on empty list starts loading`() {
        val error = ProductsListState(
            pageSize = pageSize,
            error = UiText.Resource(R.string.load_error),
        )

        val next = update.reduce(error, ProductsIntent.Retry)

        assertTrue(next.state!!.isLoading)
        assertNull(next.state!!.error)
        assertEquals(listOf(ProductsCommand.LoadFirstPage), next.commands)
    }

    @Test
    fun `open product emits navigation effect`() {
        val loaded = ProductsListState(pageSize = pageSize, items = listOf(card1))

        val next = update.reduce(loaded, ProductsIntent.OpenProduct(productId = 1))

        assertEquals(
            listOf(ProductsEffect.NavigateToProductDetail(productId = 1)),
            next.news,
        )
        assertEquals(loaded, next.state)
        assertTrue(next.commands.isEmpty())
    }
}
