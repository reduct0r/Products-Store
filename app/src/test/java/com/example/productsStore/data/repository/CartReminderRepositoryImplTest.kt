package com.example.productsStore.data.repository

import com.example.productsStore.data.reminder.CartReminderPreferences
import com.example.productsStore.data.reminder.CartReminderScheduler
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Before
import org.junit.Test

class CartReminderRepositoryImplTest {

    private val preferences: CartReminderPreferences = mockk(relaxed = true)
    private val scheduler: CartReminderScheduler = mockk(relaxed = true)
    private lateinit var repository: CartReminderRepositoryImpl

    @Before
    fun setUp() {
        repository = CartReminderRepositoryImpl(preferences, scheduler)
    }

    @Test
    fun `restore reschedules alarm when reminder is enabled`() {
        every { preferences.isEnabled() } returns true

        repository.restoreScheduleIfEnabled()

        verify(exactly = 1) { scheduler.cancel() }
        verify(exactly = 1) { scheduler.schedule() }
    }

    @Test
    fun `restore cancels alarm when reminder is disabled`() {
        every { preferences.isEnabled() } returns false

        repository.restoreScheduleIfEnabled()

        verify(exactly = 1) { scheduler.cancel() }
        verify(exactly = 0) { scheduler.schedule() }
    }
}
