package com.example.productsStore

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentFactory
import androidx.fragment.app.testing.FragmentScenario
import androidx.fragment.app.testing.launchFragmentInContainer
import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.ui.ARG_PRODUCT_ID
import com.example.productsStore.ui.cart.CartEffect
import com.example.productsStore.ui.cart.CartEvent
import com.example.productsStore.ui.cart.CartFragment
import com.example.productsStore.ui.cart.CartItemUi
import com.example.productsStore.ui.cart.CartState
import com.example.productsStore.ui.cart.CartUpdate
import com.example.productsStore.ui.detail.ProductDetailEffect
import com.example.productsStore.ui.detail.ProductDetailEvent
import com.example.productsStore.ui.detail.ProductDetailFragment
import com.example.productsStore.ui.detail.ProductDetailState
import com.example.productsStore.ui.detail.ProductDetailUpdate
import ru.tinkoff.kotea.core.KoteaStore
import ru.tinkoff.kotea.core.Store

object UiTestSupport {

    fun productDetailArgs(productId: Int) = bundleOf(ARG_PRODUCT_ID to productId)

    fun productDetail(
        id: Int = 1,
        title: String = "Product",
        imageUrl: String = "",
    ) = ProductDetail(
        id = id,
        title = title,
        description = "Description",
        rating = 4.5,
        price = 9.99,
        weight = 100,
        availabilityStatus = "In Stock",
        warrantyInformation = "1 year",
        imageUrl = imageUrl,
    )

    fun productDetailStore(state: ProductDetailState): Store<
        ProductDetailState,
        ProductDetailEvent,
        ProductDetailEffect,
        > = KoteaStore(
        initialState = state,
        update = ProductDetailUpdate(),
    )

    fun cartStore(state: CartState): Store<
        CartState,
        CartEvent,
        CartEffect,
        > = KoteaStore(
        initialState = state,
        update = CartUpdate(),
    )

    inline fun <reified T : Fragment> launchWithFactory(
        themeResId: Int,
        fragmentArgs: android.os.Bundle? = null,
        crossinline configure: T.() -> Unit,
    ): FragmentScenario<T> {
        val factory = object : FragmentFactory() {
            override fun instantiate(classLoader: ClassLoader, className: String): Fragment {
                val fragment = super.instantiate(classLoader, className) as T
                fragment.configure()
                return fragment
            }
        }
        return launchFragmentInContainer(
            fragmentArgs = fragmentArgs,
            themeResId = themeResId,
            factory = factory,
        )
    }
}
