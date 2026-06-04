package com.example.productsStore.ui.cart

import com.example.productsStore.domain.model.CartItem

/** Действия пользователя (Intent). */
sealed interface CartIntent : CartEvent {
    data class OpenProduct(val productId: Int) : CartIntent
    data object ClearCart : CartIntent
    data class ReminderChecked(val enabled: Boolean) : CartIntent
}

/** Одноразовые UI-события (Effect / News в KoTEA). */
sealed interface CartEffect {
    data class NavigateToProductDetail(val productId: Int) : CartEffect
}

/** Команды для побочных эффектов. */
sealed interface CartCommand {
    data object Observe : CartCommand
    data object Clear : CartCommand
    data class SetReminderEnabled(val enabled: Boolean) : CartCommand
}

/** Все события, поступающие в [CartUpdate]. */
sealed interface CartEvent

sealed interface CartInternalEvent : CartEvent {
    data class ItemsUpdated(val items: List<CartItem>) : CartInternalEvent
}

internal fun List<CartItem>.toUiList(): List<CartItemUi> = map { item -> item.toUi() }
