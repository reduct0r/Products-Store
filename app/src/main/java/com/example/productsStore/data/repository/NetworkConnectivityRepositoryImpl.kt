package com.example.productsStore.data.repository

import android.content.Context
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Build
import com.example.productsStore.data.network.NetworkConnectivityReceiver
import com.example.productsStore.data.network.NetworkStatusChecker
import com.example.productsStore.domain.repository.NetworkConnectivityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NetworkConnectivityRepositoryImpl(
    private val context: Context,
) : NetworkConnectivityRepository {

    private val appContext = context.applicationContext
    private val _isOnline = MutableStateFlow(NetworkStatusChecker.isOnline(appContext))
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val receiver = NetworkConnectivityReceiver(::updateOnlineState)
    private var isMonitoring = false

    override fun startMonitoring() {
        if (isMonitoring) return
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            appContext.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            appContext.registerReceiver(receiver, filter)
        }
        isMonitoring = true
        updateOnlineState()
    }

    override fun stopMonitoring() {
        if (!isMonitoring) return
        appContext.unregisterReceiver(receiver)
        isMonitoring = false
    }

    private fun updateOnlineState() {
        _isOnline.value = NetworkStatusChecker.isOnline(appContext)
    }
}
