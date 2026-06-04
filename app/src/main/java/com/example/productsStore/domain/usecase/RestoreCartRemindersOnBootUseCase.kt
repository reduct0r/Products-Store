package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.repository.CartReminderRepository

class RestoreCartRemindersOnBootUseCase(
    private val cartReminderRepository: CartReminderRepository,
) {
    operator fun invoke() {
        cartReminderRepository.restoreScheduleIfEnabled()
    }
}
