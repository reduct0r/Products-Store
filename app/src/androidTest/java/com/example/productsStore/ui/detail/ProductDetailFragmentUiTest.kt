package com.example.productsStore.ui.detail

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.Visibility
import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.productsStore.R
import com.example.productsStore.UiTestSupport
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductDetailFragmentUiTest {

    @Test
    fun productImage_isDisplayed_whenUrlIsProvided() {
        val product = UiTestSupport.productDetail(
            title = "With image",
            imageUrl = "https://cdn.example/product.webp",
        )

        UiTestSupport.launchWithFactory<ProductDetailFragment>(
            themeResId = R.style.Theme_ProductsStore,
            fragmentArgs = UiTestSupport.productDetailArgs(product.id),
        ) {
            storeFactory = {
                UiTestSupport.productDetailStore(
                    ProductDetailState.Content(product = product, isDataStale = false),
                )
            }
        }

        onView(withId(R.id.detailImage))
            .check(matches(withEffectiveVisibility(Visibility.VISIBLE)))
    }

    @Test
    fun productImage_isNotDisplayed_whenUrlIsMissing() {
        val product = UiTestSupport.productDetail(
            title = "No image",
            imageUrl = "",
        )

        UiTestSupport.launchWithFactory<ProductDetailFragment>(
            themeResId = R.style.Theme_ProductsStore,
            fragmentArgs = UiTestSupport.productDetailArgs(product.id),
        ) {
            storeFactory = {
                UiTestSupport.productDetailStore(
                    ProductDetailState.Content(product = product, isDataStale = false),
                )
            }
        }

        onView(withId(R.id.detailImage))
            .check(matches(withEffectiveVisibility(Visibility.GONE)))
    }
}
