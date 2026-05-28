package com.example.productsStore.ui.cart

import com.example.productsStore.domain.model.CartItem

/** Действия пользователя (Intent). */
sealed interface CartIntent : CartEvent {
    data object ClearCart : CartIntent
}

/** Одноразовые UI-события (Effect / News в KoTEA). */
sealed interface CartEffect

/** Команды для побочных эффектов. */
sealed interface CartCommand {
    data object Observe : CartCommand
    data object Clear : CartCommand
}

/** Все события, поступающие в [CartUpdate]. */
sealed interface CartEvent

sealed interface CartInternalEvent : CartEvent {
    data class ItemsUpdated(val items: List<CartItem>) : CartInternalEvent
}

internal fun List<CartItem>.toUiList(): List<CartItemUi> = map { item -> item.toUi() }
