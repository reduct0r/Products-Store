package com.example.productsStore.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.productsStore.di.AppGraph

class CartReminderBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        AppGraph.cartReminderRepository.restoreScheduleIfEnabled()
    }
}
