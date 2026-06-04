package com.example.productsStore.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "product_details")
data class ProductDetailEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val rating: Double,
    val price: Double,
    val weight: Int,
    val availabilityStatus: String,
    val warrantyInformation: String,
    val imageUrl: String,
    val cachedAt: Long,
)
