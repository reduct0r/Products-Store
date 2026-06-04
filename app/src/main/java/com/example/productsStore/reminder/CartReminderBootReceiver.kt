package com.example.productsStore.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class CartReminderBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val preferences = CartReminderPreferences(context)
        if (preferences.isEnabled()) {
            CartReminderScheduler(context).schedule()
        }
    }
}
