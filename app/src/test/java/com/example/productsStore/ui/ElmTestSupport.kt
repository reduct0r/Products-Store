package com.example.productsStore.ui

import ru.tinkoff.kotea.core.Next
import ru.tinkoff.kotea.core.Update

fun <State : Any, Event : Any, Command : Any, News : Any> Update<State, Event, Command, News>.reduce(
    state: State,
    event: Event,
): Next<State, Command, News> = update(state, event)
