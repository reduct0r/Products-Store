package com.example.productsStore.ui.cart

import ru.tinkoff.kotea.core.dsl.DslUpdate

class CartUpdate : DslUpdate<CartState, CartEvent, CartCommand, CartEffect>() {

    override fun NextBuilder.update(event: CartEvent) {
        when (event) {
            is CartIntent -> handleIntent(event)
            is CartInternalEvent -> handleUIEvent(event)
        }
    }

    private fun NextBuilder.handleIntent(intent: CartIntent) {
        when (intent) {
            is CartIntent.OpenProduct -> {
                news(CartEffect.NavigateToProductDetail(intent.productId))
            }
            CartIntent.ClearCart -> commands(CartCommand.Clear)
            is CartIntent.ReminderChecked -> {
                state { copy(reminderEnabled = intent.enabled) }
                commands(CartCommand.SetReminderEnabled(intent.enabled))
            }
        }
    }

    private fun NextBuilder.handleUIEvent(event: CartInternalEvent) {
        when (event) {
            is CartInternalEvent.ItemsUpdated -> {
                state { copy(items = event.items.toUiList()) }
            }
        }
    }
}
