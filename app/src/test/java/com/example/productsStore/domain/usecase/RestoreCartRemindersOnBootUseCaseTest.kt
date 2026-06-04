package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.repository.CartReminderRepository
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class RestoreCartRemindersOnBootUseCaseTest {

    @Test
    fun `invoke restores schedule through repository`() {
        val repository = mockk<CartReminderRepository>(relaxed = true)

        RestoreCartRemindersOnBootUseCase(repository)()

        verify(exactly = 1) { repository.restoreScheduleIfEnabled() }
    }
}
