package com.example.productsStore.domain.repository

interface CartReminderRepository {
    fun isEnabled(): Boolean
    fun setEnabled(enabled: Boolean)
    fun restoreScheduleIfEnabled()
}
