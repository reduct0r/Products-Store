package com.example.productsStore.di

import android.content.Context
import com.example.productsStore.data.repository.CartRepositoryImpl
import com.example.productsStore.data.repository.ProductsRepositoryImpl
import com.example.productsStore.domain.repository.CartRepository
import com.example.productsStore.domain.repository.ProductsRepository
import com.example.productsStore.domain.usecase.AddToCartUseCase
import com.example.productsStore.domain.usecase.ClearCartUseCase
import com.example.productsStore.domain.usecase.GetCartItemsUseCase
import com.example.productsStore.domain.usecase.GetProductDetailUseCase
import com.example.productsStore.domain.usecase.GetProductsPageUseCase
import com.example.productsStore.domain.usecase.ObserveCartUseCase
import com.example.productsStore.reminder.CartReminderPreferences
import com.example.productsStore.reminder.CartReminderScheduler

object AppGraph {

    private lateinit var applicationContext: Context

    fun init(context: Context) {
        applicationContext = context.applicationContext
    }

    private val database by lazy { DatabaseModule.database(applicationContext) }

    private val productsRepository: ProductsRepository by lazy {
        ProductsRepositoryImpl(
            api = NetworkModule.api,
            productDetailDao = database.productDetailDao(),
        )
    }

    private val cartRepository: CartRepository by lazy {
        CartRepositoryImpl(cartDao = database.cartDao())
    }

    val getProductsPageUseCase: GetProductsPageUseCase by lazy {
        GetProductsPageUseCase(productsRepository)
    }

    val getProductDetailUseCase: GetProductDetailUseCase by lazy {
        GetProductDetailUseCase(productsRepository)
    }

    val addToCartUseCase: AddToCartUseCase by lazy {
        AddToCartUseCase(cartRepository)
    }

    val observeCartUseCase: ObserveCartUseCase by lazy {
        ObserveCartUseCase(cartRepository)
    }

    val clearCartUseCase: ClearCartUseCase by lazy {
        ClearCartUseCase(cartRepository)
    }

    val getCartItemsUseCase: GetCartItemsUseCase by lazy {
        GetCartItemsUseCase(cartRepository)
    }

    val cartReminderPreferences: CartReminderPreferences by lazy {
        CartReminderPreferences(applicationContext)
    }

    val cartReminderScheduler: CartReminderScheduler by lazy {
        CartReminderScheduler(applicationContext)
    }
}
