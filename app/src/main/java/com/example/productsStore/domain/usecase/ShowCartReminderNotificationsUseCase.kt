package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.reminder.CartReminderNotifications
import com.example.productsStore.domain.repository.CartReminderRepository

class ShowCartReminderNotificationsUseCase(
    private val cartReminderRepository: CartReminderRepository,
    private val getCartItems: GetCartItemsUseCase,
    private val notifications: CartReminderNotifications,
) {
    suspend operator fun invoke() {
        if (!cartReminderRepository.isEnabled()) return
        val items = getCartItems()
        if (items.isNotEmpty()) {
            notifications.show(items)
        }
    }
}
