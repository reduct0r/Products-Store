package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.repository.CartReminderRepository

class SetCartReminderEnabledUseCase(
    private val cartReminderRepository: CartReminderRepository,
) {
    operator fun invoke(enabled: Boolean) {
        cartReminderRepository.setEnabled(enabled)
    }
}
