package com.example.productsStore.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.productsStore.di.AppGraph
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CartReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (!CartReminderPreferences(context).isEnabled()) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val items = AppGraph.getCartItemsUseCase()
                if (items.isNotEmpty()) {
                    CartReminderNotifier(context).show(items)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
