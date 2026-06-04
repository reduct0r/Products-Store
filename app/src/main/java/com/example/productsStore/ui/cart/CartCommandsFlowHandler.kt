package com.example.productsStore.ui.cart

import com.example.productsStore.domain.usecase.ClearCartUseCase
import com.example.productsStore.domain.usecase.ObserveCartUseCase
import com.example.productsStore.domain.usecase.SetCartReminderEnabledUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import ru.tinkoff.kotea.core.CommandsFlowHandler

class CartCommandsFlowHandler(
    private val observeCart: ObserveCartUseCase,
    private val clearCart: ClearCartUseCase,
    private val setCartReminderEnabled: SetCartReminderEnabledUseCase,
) : CommandsFlowHandler<CartCommand, CartEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<CartCommand>): Flow<CartEvent> {
        val cartUpdates = observeCart().map { items -> CartInternalEvent.ItemsUpdated(items) }
        val commandResults = commands.flatMapMerge { command ->
            when (command) {
                CartCommand.Observe -> emptyFlow<CartEvent>()
                CartCommand.Clear -> flow<CartEvent> {
                    clearCart()
                }
                is CartCommand.SetReminderEnabled -> flow<CartEvent> {
                    setCartReminderEnabled(command.enabled)
                }
            }
        }
        return merge(cartUpdates, commandResults)
    }
}
