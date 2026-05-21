package com.example.productsStore.ui

import android.content.Context
import androidx.annotation.StringRes

sealed interface UiText {
    @get:StringRes
    val resId: Int

    data class Resource(@param:StringRes override val resId: Int) : UiText
}

fun UiText.asString(context: Context): String = when (this) {
    is UiText.Resource -> context.getString(resId)
}
