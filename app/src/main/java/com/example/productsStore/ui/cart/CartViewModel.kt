package com.example.productsStore.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsStore.domain.usecase.ClearCartUseCase
import com.example.productsStore.domain.usecase.ObserveCartUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CartViewModel(
    private val observeCart: ObserveCartUseCase,
    private val clearCart: ClearCartUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CartState())
    val state: StateFlow<CartState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeCart().collect { items ->
                _state.update { CartState(items = items.map { cartItem -> cartItem.toUi() }) }
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            clearCart.invoke()
        }
    }
}
