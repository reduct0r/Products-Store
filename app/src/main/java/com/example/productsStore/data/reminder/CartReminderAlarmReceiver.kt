package com.example.productsStore.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.productsStore.di.AppGraph
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CartReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AppGraph.showCartReminderNotificationsUseCase()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
