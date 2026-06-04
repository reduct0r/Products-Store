package com.example.productsStore.di

import android.content.Context
import com.example.productsStore.data.reminder.CartReminderNotifier
import com.example.productsStore.data.repository.CartReminderRepositoryImpl
import com.example.productsStore.data.repository.CartRepositoryImpl
import com.example.productsStore.data.repository.NetworkConnectivityRepositoryImpl
import com.example.productsStore.data.repository.ProductsRepositoryImpl
import com.example.productsStore.domain.reminder.CartReminderNotifications
import com.example.productsStore.domain.repository.CartReminderRepository
import com.example.productsStore.domain.repository.CartRepository
import com.example.productsStore.domain.repository.NetworkConnectivityRepository
import com.example.productsStore.domain.repository.ProductsRepository
import com.example.productsStore.domain.usecase.AddToCartUseCase
import com.example.productsStore.domain.usecase.ClearCartUseCase
import com.example.productsStore.domain.usecase.GetCartItemsUseCase
import com.example.productsStore.domain.usecase.GetProductDetailUseCase
import com.example.productsStore.domain.usecase.GetProductsPageUseCase
import com.example.productsStore.domain.usecase.IsCartReminderEnabledUseCase
import com.example.productsStore.domain.usecase.ObserveCartUseCase
import com.example.productsStore.domain.usecase.ObserveNetworkConnectivityUseCase
import com.example.productsStore.domain.usecase.RestoreCartRemindersOnBootUseCase
import com.example.productsStore.domain.usecase.SetCartReminderEnabledUseCase
import com.example.productsStore.domain.usecase.ShowCartReminderNotificationsUseCase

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

    val cartReminderRepository: CartReminderRepository by lazy {
        CartReminderRepositoryImpl(applicationContext)
    }

    val networkConnectivityRepository: NetworkConnectivityRepository by lazy {
        NetworkConnectivityRepositoryImpl(applicationContext)
    }

    private val cartReminderNotifications: CartReminderNotifications by lazy {
        CartReminderNotifier(applicationContext)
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

    val setCartReminderEnabledUseCase: SetCartReminderEnabledUseCase by lazy {
        SetCartReminderEnabledUseCase(cartReminderRepository)
    }

    val isCartReminderEnabledUseCase: IsCartReminderEnabledUseCase by lazy {
        IsCartReminderEnabledUseCase(cartReminderRepository)
    }

    val showCartReminderNotificationsUseCase: ShowCartReminderNotificationsUseCase by lazy {
        ShowCartReminderNotificationsUseCase(
            cartReminderRepository = cartReminderRepository,
            getCartItems = getCartItemsUseCase,
            notifications = cartReminderNotifications,
        )
    }

    val restoreCartRemindersOnBootUseCase: RestoreCartRemindersOnBootUseCase by lazy {
        RestoreCartRemindersOnBootUseCase(cartReminderRepository)
    }

    val observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase by lazy {
        ObserveNetworkConnectivityUseCase(networkConnectivityRepository)
    }
}
