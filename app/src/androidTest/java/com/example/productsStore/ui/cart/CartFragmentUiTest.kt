package com.example.productsStore.ui.cart

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.productsStore.R
import com.example.productsStore.UiTestSupport
import org.hamcrest.Matchers.not
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartFragmentUiTest {

    @Test
    fun clearCartButton_isHidden_whenCartIsEmpty() {
        UiTestSupport.launchWithFactory<CartFragment>(
            themeResId = R.style.Theme_ProductsStore,
        ) {
            storeFactory = { UiTestSupport.cartStore(CartState()) }
        }

        onView(withId(R.id.clearCartButton)).check(matches(not(isDisplayed())))
    }

    @Test
    fun clearCartButton_isVisible_whenCartHasItems() {
        UiTestSupport.launchWithFactory<CartFragment>(
            themeResId = R.style.Theme_ProductsStore,
        ) {
            storeFactory = {
                UiTestSupport.cartStore(
                    CartState(
                        items = listOf(
                            CartItemUi(
                                productId = 1,
                                title = "Book",
                                price = 10.0,
                                imageUrl = "",
                                quantity = 1,
                            ),
                        ),
                    ),
                )
            }
        }

        onView(withId(R.id.clearCartButton)).check(matches(isDisplayed()))
    }

    @Test
    fun cartItem_showsCorrectQuantity() {
        val quantity = 3
        UiTestSupport.launchWithFactory<CartFragment>(
            themeResId = R.style.Theme_ProductsStore,
        ) {
            storeFactory = {
                UiTestSupport.cartStore(
                    CartState(
                        items = listOf(
                            CartItemUi(
                                productId = 42,
                                title = "Quantity test",
                                price = 10.0,
                                imageUrl = "",
                                quantity = quantity,
                            ),
                        ),
                    ),
                )
            }
        }

        onView(withText("×$quantity")).check(matches(isDisplayed()))
    }
}
