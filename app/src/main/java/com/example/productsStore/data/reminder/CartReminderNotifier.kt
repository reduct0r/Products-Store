package com.example.productsStore.data.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.productsStore.MainActivity
import com.example.productsStore.R
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.reminder.CartReminderNotifications
import com.example.productsStore.ui.ARG_PRODUCT_ID

class CartReminderNotifier(
    private val context: Context,
) : CartReminderNotifications {

    private val notificationManager =
        context.getSystemService(NotificationManager::class.java)

    override fun show(items: List<CartItem>) {
        ensureChannel()
        items.forEach { item -> showForItem(item) }
    }

    private fun showForItem(item: CartItem) {
        val title = context.getString(R.string.cart_reminder_notification_title, item.quantity)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.outline_book_24)
            .setContentTitle(title)
            .setContentText(item.title)
            .setStyle(NotificationCompat.BigTextStyle().bigText(item.title))
            .addAction(
                R.drawable.outline_book_24,
                context.getString(R.string.cart_reminder_open_details),
                openDetailsPendingIntent(item.productId),
            )
            .setAutoCancel(true)
            .build()
        notificationManager.notify(item.productId, notification)
    }

    private fun openDetailsPendingIntent(productId: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_PRODUCT_ID, productId)
        }
        return PendingIntent.getActivity(
            context,
            productId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.cart_reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        notificationManager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "cart_reminder"
        const val EXTRA_PRODUCT_ID = ARG_PRODUCT_ID
    }
}
