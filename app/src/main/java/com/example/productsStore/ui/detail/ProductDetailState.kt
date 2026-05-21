package com.example.productsStore.ui.detail

import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.ui.UiText

sealed interface ProductDetailState {
    data object Loading : ProductDetailState
    data class Content(val product: ProductDetail) : ProductDetailState
    data class Error(val message: UiText) : ProductDetailState
}
