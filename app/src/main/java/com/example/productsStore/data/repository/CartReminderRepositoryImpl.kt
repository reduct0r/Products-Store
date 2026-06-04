package com.example.productsStore.data.repository

import android.content.Context
import com.example.productsStore.data.reminder.CartReminderPreferences
import com.example.productsStore.data.reminder.CartReminderScheduler
import com.example.productsStore.domain.repository.CartReminderRepository

class CartReminderRepositoryImpl(
    context: Context,
) : CartReminderRepository {

    private val preferences = CartReminderPreferences(context)
    private val scheduler = CartReminderScheduler(context)

    override fun isEnabled(): Boolean = preferences.isEnabled()

    override fun setEnabled(enabled: Boolean) {
        preferences.setEnabled(enabled)
        if (enabled) {
            scheduler.schedule()
        } else {
            scheduler.cancel()
        }
    }

    override fun restoreScheduleIfEnabled() {
        if (isEnabled()) {
            scheduler.schedule()
        }
    }
}
