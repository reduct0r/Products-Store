package com.example.productsStore.data.network

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager

class NetworkConnectivityReceiver(
    private val onConnectivityChanged: () -> Unit,
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == ConnectivityManager.CONNECTIVITY_ACTION) {
            onConnectivityChanged()
        }
    }
}
