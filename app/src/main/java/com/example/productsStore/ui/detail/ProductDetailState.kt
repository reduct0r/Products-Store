package com.example.productsStore.ui.detail

import com.example.productsStore.domain.model.ProductDetail

sealed interface ProductDetailState {
    data object Loading : ProductDetailState
    data class Content(
        val product: ProductDetail,
        val isDataStale: Boolean = false,
    ) : ProductDetailState
    data object Error : ProductDetailState
}
