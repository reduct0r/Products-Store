package com.example.productsStore.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsStore.domain.usecase.AddToCartUseCase
import com.example.productsStore.domain.usecase.GetProductDetailUseCase
import com.example.productsStore.util.runSuspendCatching
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val getProductDetail: GetProductDetailUseCase,
    private val addToCart: AddToCartUseCase,
    private val productId: Int,
) : ViewModel() {

    private val _state = MutableStateFlow<ProductDetailState>(ProductDetailState.Loading)
    val state: StateFlow<ProductDetailState> = _state.asStateFlow()

    private val _addedToCartEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val addedToCartEvents: SharedFlow<Unit> = _addedToCartEvents.asSharedFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { ProductDetailState.Loading }
            runSuspendCatching { getProductDetail(productId) }
                .onSuccess { result ->
                    _state.update {
                        ProductDetailState.Content(
                            product = result.product,
                            isDataStale = result.isStale,
                        )
                    }
                }
                .onFailure { _state.update { ProductDetailState.Error } }
        }
    }

    fun addToCart() {
        val content = _state.value as? ProductDetailState.Content ?: return
        viewModelScope.launch {
            addToCart(content.product)
            _addedToCartEvents.emit(Unit)
        }
    }
}
