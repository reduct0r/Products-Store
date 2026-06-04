package com.example.productsStore

import android.app.Application
import com.example.productsStore.di.AppGraph

class ProductsStoreApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
        AppGraph.networkConnectivityRepository.startMonitoring()
    }
}
