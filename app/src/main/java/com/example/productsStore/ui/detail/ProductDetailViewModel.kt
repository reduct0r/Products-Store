package com.example.productsStore.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.productsStore.R
import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.ui.UiText
import com.example.productsStore.domain.usecase.GetProductDetailUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ProductDetailState {
    data object Loading : ProductDetailState
    data class Content(val product: ProductDetail) : ProductDetailState
    data class Error(val message: UiText) : ProductDetailState
}

class ProductDetailViewModel(
    private val getProductDetail: GetProductDetailUseCase,
    private val productId: Int,
) : ViewModel() {

    private val _state = MutableStateFlow<ProductDetailState>(ProductDetailState.Loading)
    val state: StateFlow<ProductDetailState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = ProductDetailState.Loading
            runCatching { getProductDetail(productId) }
                .onSuccess { detail -> _state.value = ProductDetailState.Content(detail) }
                .onFailure {
                    _state.value = ProductDetailState.Error(UiText.Resource(R.string.load_error))
                }
        }
    }

    class Factory(
        private val getProductDetail: GetProductDetailUseCase,
        private val productId: Int,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ProductDetailViewModel::class.java))
            return ProductDetailViewModel(getProductDetail, productId) as T
        }
    }
}
