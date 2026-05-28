package com.example.productsStore.ui.products

import com.example.productsStore.R
import com.example.productsStore.ui.UiText
import ru.tinkoff.kotea.core.dsl.DslUpdate

class ProductsUpdate : DslUpdate<ProductsListState, ProductsEvent, ProductsCommand, ProductsEffect>() {

    override fun NextBuilder.update(event: ProductsEvent) {
        when (event) {
            is ProductsIntent -> handleIntent(event)
            is ProductsInternalEvent -> handleInternal(event)
        }
    }

    private fun NextBuilder.handleIntent(intent: ProductsIntent) {
        when (intent) {
            is ProductsIntent.OpenProduct -> {
                news(ProductsEffect.NavigateToProductDetail(intent.productId))
            }
            ProductsIntent.LoadMore -> {
                if (state.isLoading || state.isLoadingMore) return
                if (state.loadedCount >= state.totalOnServer) return
                if (state.items.isEmpty()) return
                state { copy(isLoadingMore = true, showFooterError = false) }
                commands(ProductsCommand.LoadMore(skip = state.loadedCount))
            }
            ProductsIntent.Retry -> {
                if (!state.isLoading && state.items.isEmpty()) {
                    state {
                        copy(
                            isLoading = true,
                            error = null,
                            showFooterError = false,
                            isLoadingMore = false,
                        )
                    }
                    commands(ProductsCommand.LoadFirstPage)
                }
            }
            ProductsIntent.AcknowledgeFooterError -> {
                state { copy(showFooterError = false) }
            }
        }
    }

    private fun NextBuilder.handleInternal(event: ProductsInternalEvent) {
        when (event) {
            is ProductsInternalEvent.FirstPageLoaded -> {
                state {
                    copy(
                        items = event.items,
                        totalOnServer = event.total,
                        loadedCount = event.loadedCount,
                        isLoading = false,
                        error = null,
                    )
                }
            }
            ProductsInternalEvent.FirstPageFailed -> {
                state {
                    copy(
                        isLoading = false,
                        error = UiText.Resource(R.string.load_error),
                    )
                }
            }
            is ProductsInternalEvent.MorePageLoaded -> {
                val merged = (state.items + event.items).distinctBy { card -> card.id }
                state {
                    copy(
                        items = merged,
                        loadedCount = loadedCount + event.addedCount,
                        isLoadingMore = false,
                        showFooterError = false,
                    )
                }
            }
            ProductsInternalEvent.MorePageFailed -> {
                state {
                    copy(
                        isLoadingMore = false,
                        showFooterError = true,
                    )
                }
            }
        }
    }
}
