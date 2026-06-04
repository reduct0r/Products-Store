package com.example.productsStore.ui.cart

import com.example.productsStore.domain.usecase.ClearCartUseCase
import com.example.productsStore.domain.usecase.ObserveCartUseCase
import com.example.productsStore.reminder.CartReminderPreferences
import com.example.productsStore.reminder.CartReminderScheduler
import ru.tinkoff.kotea.core.KoteaStore
import ru.tinkoff.kotea.core.Store

fun createCartStore(
    observeCart: ObserveCartUseCase,
    clearCart: ClearCartUseCase,
    reminderPreferences: CartReminderPreferences,
    reminderScheduler: CartReminderScheduler,
    reminderEnabled: Boolean = reminderPreferences.isEnabled(),
): Store<CartState, CartEvent, CartEffect> = KoteaStore(
    initialState = CartState(reminderEnabled = reminderEnabled),
    initialCommands = listOf(CartCommand.Observe),
    commandsFlowHandlers = listOf(
        CartCommandsFlowHandler(
            observeCart = observeCart,
            clearCart = clearCart,
            reminderPreferences = reminderPreferences,
            reminderScheduler = reminderScheduler,
        ),
    ),
    update = CartUpdate(),
)
