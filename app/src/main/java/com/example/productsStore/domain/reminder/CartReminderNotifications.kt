package com.example.productsStore.domain.reminder

import com.example.productsStore.domain.model.CartItem

interface CartReminderNotifications {
    fun show(items: List<CartItem>)
}
