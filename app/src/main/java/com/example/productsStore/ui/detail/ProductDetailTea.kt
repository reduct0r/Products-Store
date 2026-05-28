package com.example.productsStore.ui.detail

import com.example.productsStore.domain.model.ProductDetail

/** Действия пользователя (Intent). */
sealed interface ProductDetailIntent : ProductDetailEvent {
    data object Retry : ProductDetailIntent
    data object AddToCart : ProductDetailIntent
}

/** Одноразовые UI-события (Effect / News в KoTEA). */
sealed interface ProductDetailEffect {
    data object AddedToCart : ProductDetailEffect
}

/** Команды для побочных эффектов. */
sealed interface ProductDetailCommand {
    data object Load : ProductDetailCommand
    data class AddToCart(val product: ProductDetail) : ProductDetailCommand
}

/** Все события, поступающие в [ProductDetailUpdate]. */
sealed interface ProductDetailEvent

sealed interface ProductDetailInternalEvent : ProductDetailEvent {
    data class Loaded(
        val product: ProductDetail,
        val isDataStale: Boolean,
    ) : ProductDetailInternalEvent

    data object LoadFailed : ProductDetailInternalEvent

    data object AddToCartCompleted : ProductDetailInternalEvent
}
