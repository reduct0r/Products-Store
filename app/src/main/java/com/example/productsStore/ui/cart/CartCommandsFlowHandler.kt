package com.example.productsStore.ui.cart

import com.example.productsStore.domain.usecase.ClearCartUseCase
import com.example.productsStore.domain.usecase.ObserveCartUseCase
import com.example.productsStore.reminder.CartReminderPreferences
import com.example.productsStore.reminder.CartReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import ru.tinkoff.kotea.core.CommandsFlowHandler

class CartCommandsFlowHandler(
    private val observeCart: ObserveCartUseCase,
    private val clearCart: ClearCartUseCase,
    private val reminderPreferences: CartReminderPreferences,
    private val reminderScheduler: CartReminderScheduler,
) : CommandsFlowHandler<CartCommand, CartEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<CartCommand>): Flow<CartEvent> =
        commands.flatMapLatest { command ->
            when (command) {
                CartCommand.Observe ->
                    observeCart().map { items -> CartInternalEvent.ItemsUpdated(items) }
                CartCommand.Clear -> flow {
                    clearCart()
                }
                is CartCommand.SetReminderEnabled -> flow {
                    reminderPreferences.setEnabled(command.enabled)
                    if (command.enabled) {
                        reminderScheduler.schedule()
                    } else {
                        reminderScheduler.cancel()
                    }
                }
            }
        }
}
