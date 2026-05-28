package com.example.productsStore.ui.products

import com.example.productsStore.domain.model.ProductSummary
import com.example.productsStore.ui.UiText

/** Действия пользователя (Intent). */
sealed interface ProductsIntent : ProductsEvent {
    data class OpenProduct(val productId: Int) : ProductsIntent
    data object LoadMore : ProductsIntent
    data object Retry : ProductsIntent
    data object AcknowledgeFooterError : ProductsIntent
}

/** Одноразовые UI-события (Effect / News в KoTEA). */
sealed interface ProductsEffect {
    data class NavigateToProductDetail(val productId: Int) : ProductsEffect
}

/** Команды для побочных эффектов (загрузка данных). */
sealed interface ProductsCommand {
    data object LoadFirstPage : ProductsCommand
    data class LoadMore(val skip: Int) : ProductsCommand
}

/** Все события, поступающие в [ProductsUpdate]. */
sealed interface ProductsEvent

sealed interface ProductsInternalEvent : ProductsEvent {
    data class FirstPageLoaded(
        val items: List<ProductCardUi>,
        val total: Int,
        val loadedCount: Int,
    ) : ProductsInternalEvent

    data object FirstPageFailed : ProductsInternalEvent

    data class MorePageLoaded(
        val items: List<ProductCardUi>,
        val addedCount: Int,
    ) : ProductsInternalEvent

    data object MorePageFailed : ProductsInternalEvent
}

internal fun List<ProductSummary>.toCardUiList(): List<ProductCardUi> =
    map { summary -> summary.toCardUi() }
