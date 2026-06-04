package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.repository.CartReminderRepository

class IsCartReminderEnabledUseCase(
    private val cartReminderRepository: CartReminderRepository,
) {
    operator fun invoke(): Boolean = cartReminderRepository.isEnabled()
}
