package com.example.productsStore.data.repository

import android.content.Context
import com.example.productsStore.data.reminder.CartReminderPreferences
import com.example.productsStore.data.reminder.CartReminderScheduler
import com.example.productsStore.domain.repository.CartReminderRepository

class CartReminderRepositoryImpl : CartReminderRepository {

    private val preferences: CartReminderPreferences
    private val scheduler: CartReminderScheduler

    constructor(context: Context) {
        preferences = CartReminderPreferences(context)
        scheduler = CartReminderScheduler(context)
    }

    internal constructor(
        preferences: CartReminderPreferences,
        scheduler: CartReminderScheduler,
    ) {
        this.preferences = preferences
        this.scheduler = scheduler
    }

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
        scheduler.cancel()
        if (isEnabled()) {
            scheduler.schedule()
        }
    }
}
