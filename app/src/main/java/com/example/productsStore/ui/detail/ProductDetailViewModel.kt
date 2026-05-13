package com.example.productsstore.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.productsstore.data.ProductRepository
import com.example.productsstore.data.remote.dto.ProductDetailDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ProductDetailState {
    data object Loading : ProductDetailState
    data class Content(val product: ProductDetailDto) : ProductDetailState
    data class Error(val message: String) : ProductDetailState
}

class ProductDetailViewModel(
    private val repository: ProductRepository,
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
            runCatching { repository.fetchProduct(productId) }
                .onSuccess { dto -> _state.value = ProductDetailState.Content(dto) }
                .onFailure { e ->
                    _state.value = ProductDetailState.Error(e.message ?: "Ошибка загрузки")
                }
        }
    }

    class Factory(
        private val repository: ProductRepository,
        private val productId: Int,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ProductDetailViewModel::class.java))
            return ProductDetailViewModel(repository, productId) as T
        }
    }
}
