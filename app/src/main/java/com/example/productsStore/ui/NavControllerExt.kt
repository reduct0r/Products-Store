package com.example.productsStore.ui

import android.os.Bundle
import androidx.annotation.IdRes
import androidx.navigation.NavController

fun NavController.navigateSafely(@IdRes destinationId: Int, args: Bundle? = null) {
    if (currentDestination == null) return
    val action = currentDestination?.getAction(destinationId)
    if (action != null) {
        navigate(action.actionId, args)
        return
    }
    if (graph.findNode(destinationId) != null) {
        navigate(destinationId, args)
    }
}
