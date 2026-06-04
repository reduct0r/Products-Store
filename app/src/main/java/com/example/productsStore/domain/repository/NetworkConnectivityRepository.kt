package com.example.productsStore.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface NetworkConnectivityRepository {
    val isOnline: StateFlow<Boolean>
    fun startMonitoring()
    fun stopMonitoring()
}
