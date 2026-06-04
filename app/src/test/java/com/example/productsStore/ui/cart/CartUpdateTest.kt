package com.example.productsStore.ui.cart

import com.example.productsStore.TestFixtures
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.ui.reduce
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CartUpdateTest {

    private lateinit var update: CartUpdate

    @Before
    fun setUp() {
        update = CartUpdate()
    }

    @Test
    fun `items updated refreshes cart state`() {
        val item = CartItem(
            productId = TestFixtures.PRODUCT_ID,
            title = "In cart",
            price = 9.99,
            imageUrl = "https://cdn.example/cart.webp",
            quantity = 2,
        )

        val next = update.reduce(
            CartState(),
            CartInternalEvent.ItemsUpdated(items = listOf(item)),
        )

        assertEquals(1, next.state!!.items.size)
        assertEquals(TestFixtures.PRODUCT_ID, next.state!!.items.first().productId)
        assertEquals(2, next.state!!.items.first().quantity)
        assertTrue(next.news.isEmpty())
    }

    @Test
    fun `clear cart sends clear command`() {
        val withItems = CartState(
            items = listOf(
                CartItemUi(
                    productId = 1,
                    title = "A",
                    price = 1.0,
                    imageUrl = "",
                    quantity = 1,
                ),
            ),
        )

        val next = update.reduce(withItems, CartIntent.ClearCart)

        assertEquals(listOf(CartCommand.Clear), next.commands)
        assertEquals(withItems, next.state)
    }

    @Test
    fun `reminder checked updates state and schedules alarm`() {
        val next = update.reduce(CartState(), CartIntent.ReminderChecked(enabled = true))

        assertEquals(true, next.state!!.reminderEnabled)
        assertEquals(listOf(CartCommand.SetReminderEnabled(true)), next.commands)
    }

    @Test
    fun `reminder unchecked cancels alarm`() {
        val enabled = CartState(reminderEnabled = true)

        val next = update.reduce(enabled, CartIntent.ReminderChecked(enabled = false))

        assertEquals(false, next.state!!.reminderEnabled)
        assertEquals(listOf(CartCommand.SetReminderEnabled(false)), next.commands)
    }

    @Test
    fun `open product emits navigation effect`() {
        val next = update.reduce(CartState(), CartIntent.OpenProduct(TestFixtures.PRODUCT_ID))

        assertEquals(
            listOf(CartEffect.NavigateToProductDetail(productId = TestFixtures.PRODUCT_ID)),
            next.news,
        )
        assertEquals(CartState(), next.state)
        assertTrue(next.commands.isEmpty())
    }
}
