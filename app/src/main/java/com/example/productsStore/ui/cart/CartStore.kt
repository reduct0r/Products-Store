package com.example.productsStore.ui.cart

import com.example.productsStore.domain.usecase.ClearCartUseCase
import com.example.productsStore.domain.usecase.ObserveCartUseCase
import ru.tinkoff.kotea.core.KoteaStore
import ru.tinkoff.kotea.core.Store

fun createCartStore(
    observeCart: ObserveCartUseCase,
    clearCart: ClearCartUseCase,
): Store<CartState, CartEvent, CartEffect> = KoteaStore(
    initialState = CartState(),
    initialCommands = listOf(CartCommand.Observe),
    commandsFlowHandlers = listOf(CartCommandsFlowHandler(observeCart, clearCart)),
    update = CartUpdate(),
)
