package com.example.productsStore.ui.products

import com.example.productsStore.ui.UiText

data class ProductsListState(
    val items: List<ProductCardUi> = emptyList(),
    val totalOnServer: Int = 0,
    val loadedCount: Int = 0,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: UiText? = null,
    val showFooterError: Boolean = false,
    val pageSize: Int,
)
