package com.example.productsStore.ui.detail

import ru.tinkoff.kotea.core.dsl.DslUpdate

class ProductDetailUpdate : DslUpdate<
    ProductDetailState,
    ProductDetailEvent,
    ProductDetailCommand,
    ProductDetailEffect,
>() {

    override fun NextBuilder.update(event: ProductDetailEvent) {
        when (event) {
            is ProductDetailIntent -> handleIntent(event)
            is ProductDetailInternalEvent -> handleInternal(event)
        }
    }

    private fun NextBuilder.handleIntent(intent: ProductDetailIntent) {
        when (intent) {
            ProductDetailIntent.Retry -> {
                state { ProductDetailState.Loading }
                commands(ProductDetailCommand.Load)
            }
            ProductDetailIntent.AddToCart -> {
                val content = state as? ProductDetailState.Content ?: return
                commands(ProductDetailCommand.AddToCart(content.product))
            }
        }
    }

    private fun NextBuilder.handleInternal(event: ProductDetailInternalEvent) {
        when (event) {
            is ProductDetailInternalEvent.Loaded -> {
                state {
                    ProductDetailState.Content(
                        product = event.product,
                        isDataStale = event.isDataStale,
                    )
                }
            }
            ProductDetailInternalEvent.LoadFailed -> {
                state { ProductDetailState.Error }
            }
            ProductDetailInternalEvent.AddToCartCompleted -> {
                news(ProductDetailEffect.AddedToCart)
            }
        }
    }
}
