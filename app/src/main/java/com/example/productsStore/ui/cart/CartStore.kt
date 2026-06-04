package com.example.productsStore.ui.cart

import com.example.productsStore.domain.usecase.ClearCartUseCase
import com.example.productsStore.domain.usecase.IsCartReminderEnabledUseCase
import com.example.productsStore.domain.usecase.ObserveCartUseCase
import com.example.productsStore.domain.usecase.SetCartReminderEnabledUseCase
import ru.tinkoff.kotea.core.KoteaStore
import ru.tinkoff.kotea.core.Store

fun createCartStore(
    observeCart: ObserveCartUseCase,
    clearCart: ClearCartUseCase,
    setCartReminderEnabled: SetCartReminderEnabledUseCase,
    isCartReminderEnabled: IsCartReminderEnabledUseCase,
): Store<CartState, CartEvent, CartEffect> = KoteaStore(
    initialState = CartState(reminderEnabled = isCartReminderEnabled()),
    initialCommands = listOf(CartCommand.Observe),
    commandsFlowHandlers = listOf(
        CartCommandsFlowHandler(
            observeCart = observeCart,
            clearCart = clearCart,
            setCartReminderEnabled = setCartReminderEnabled,
        ),
    ),
    update = CartUpdate(),
)
