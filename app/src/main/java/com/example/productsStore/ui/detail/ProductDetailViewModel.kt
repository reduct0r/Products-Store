package com.example.productsStore.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsStore.R
import com.example.productsStore.ui.UiText
import com.example.productsStore.domain.usecase.GetProductDetailUseCase
import com.example.productsStore.util.runSuspendCatching
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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
            runSuspendCatching { getProductDetail(productId) }
                .onSuccess { detail -> _state.value = ProductDetailState.Content(detail) }
                .onFailure {
                    _state.value = ProductDetailState.Error(UiText.Resource(R.string.load_error))
                }
        }
    }
}
