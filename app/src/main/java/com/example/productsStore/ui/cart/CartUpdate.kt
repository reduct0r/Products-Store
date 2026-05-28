package com.example.productsStore.ui.cart

import ru.tinkoff.kotea.core.dsl.DslUpdate

class CartUpdate : DslUpdate<CartState, CartEvent, CartCommand, CartEffect>() {

    override fun NextBuilder.update(event: CartEvent) {
        when (event) {
            is CartIntent -> handleIntent(event)
            is CartInternalEvent -> handleInternal(event)
        }
    }

    private fun NextBuilder.handleIntent(intent: CartIntent) {
        when (intent) {
            is CartIntent.OpenProduct -> {
                news(CartEffect.NavigateToProductDetail(intent.productId))
            }
            CartIntent.ClearCart -> commands(CartCommand.Clear)
        }
    }

    private fun NextBuilder.handleInternal(event: CartInternalEvent) {
        when (event) {
            is CartInternalEvent.ItemsUpdated -> {
                state { copy(items = event.items.toUiList()) }
            }
        }
    }
}
