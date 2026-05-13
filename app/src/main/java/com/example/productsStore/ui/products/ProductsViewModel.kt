package com.example.productsStore.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.productsStore.R
import com.example.productsStore.domain.usecase.GetProductsPageUseCase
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
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val footerError: String? = null,
    val pageSize: Int,
)

class ProductsViewModel(
    private val getProductsPage: GetProductsPageUseCase,
    private val pageSize: Int,
) : ViewModel() {

    private val _state = MutableStateFlow(ProductsListState(pageSize = pageSize))
    val state: StateFlow<ProductsListState> = _state.asStateFlow()

    init {
        loadFirstPage()
    }

    private fun loadFirstPage() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    footerError = null,
                    isLoadingMore = false,
                )
            }
            runCatching { getProductsPage(skip = 0, limit = pageSize) }
                .onSuccess { page ->
                    _state.update {
                        it.copy(
                            items = page.items.map { summary -> summary.toCardUi() },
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
                            error = e.message ?: R.string.load_error.toString(),
                        )
                    }
                }
        }
    }

    fun loadMore() {
        val snapshot = _state.value
        if (snapshot.isLoading || snapshot.isLoadingMore) return
        if (snapshot.loadedCount >= snapshot.totalOnServer) return
        if (snapshot.items.isEmpty()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true, footerError = null) }
            val skip = snapshot.loadedCount
            runCatching { getProductsPage(skip = skip, limit = pageSize) }
                .onSuccess { page ->
                    _state.update { cur ->
                        val appended = page.items.map { summary -> summary.toCardUi() }
                        val merged = (cur.items + appended).distinctBy { card -> card.id }
                        cur.copy(
                            items = merged,
                            loadedCount = cur.loadedCount + page.items.size,
                            isLoadingMore = false,
                            footerError = null,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoadingMore = false,
                            footerError = e.message ?: R.string.load_error.toString(),
                        )
                    }
                }
        }
    }

    fun acknowledgeFooterError() {
        _state.update { it.copy(footerError = null) }
    }

    fun retry() {
        if (!_state.value.isLoading && _state.value.items.isEmpty()) {
            loadFirstPage()
        }
    }

    class Factory(
        private val getProductsPage: GetProductsPageUseCase,
        private val pageSize: Int,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ProductsViewModel::class.java))
            return ProductsViewModel(getProductsPage, pageSize) as T
        }
    }
}
