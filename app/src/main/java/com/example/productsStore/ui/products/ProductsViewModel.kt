package com.example.productsstore.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.productsstore.data.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductsListState(
    val items: List<ProductCardUi> = emptyList(),
    val totalOnServer: Int = 0,
    val loadedCount: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val pageSize: Int,
)

class ProductsViewModel(
    private val repository: ProductRepository,
    private val pageSize: Int,
) : ViewModel() {

    private val _state = MutableStateFlow(ProductsListState(pageSize = pageSize))
    val state: StateFlow<ProductsListState> = _state.asStateFlow()

    init {
        loadFirstPage()
    }

    private fun loadFirstPage() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.fetchProductPage(skip = 0, limit = pageSize) }
                .onSuccess { page ->
                    _state.update {
                        it.copy(
                            items = page.items.map { dto -> dto.toCardUi() },
                            totalOnServer = page.total,
                            loadedCount = page.items.size,
                            isLoading = false,
                            error = null,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Ошибка загрузки",
                        )
                    }
                }
        }
    }

    fun retry() {
        if (_state.value.items.isEmpty() && !_state.value.isLoading) {
            loadFirstPage()
        }
    }

    class Factory(
        private val repository: ProductRepository,
        private val pageSize: Int,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ProductsViewModel::class.java))
            return ProductsViewModel(repository, pageSize) as T
        }
    }
}
