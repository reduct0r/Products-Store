package com.example.productsstore.ui.products

import android.util.DisplayMetrics

/**
 * N ≈ (высота экрана / высота карточки) × 2 — см. задание.
 * Высота карточки задана в dp и должна соответствовать [item_product.xml].
 */
object PageSizeHelper {

    private const val CARD_HEIGHT_DP = 88f
    private const val MIN_PAGE = 10
    private const val MAX_PAGE = 50

    fun initialPageSize(displayMetrics: DisplayMetrics): Int {
        val density = displayMetrics.density
        val cardPx = (CARD_HEIGHT_DP * density).toInt().coerceAtLeast(1)
        val rows = (displayMetrics.heightPixels / cardPx).coerceAtLeast(1)
        return (rows * 2).coerceIn(MIN_PAGE, MAX_PAGE)
    }
}
