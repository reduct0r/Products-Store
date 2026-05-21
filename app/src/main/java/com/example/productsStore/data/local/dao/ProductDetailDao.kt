package com.example.productsStore.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.productsStore.data.local.entity.ProductDetailEntity

@Dao
interface ProductDetailDao {

    @Query("SELECT * FROM product_details WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ProductDetailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ProductDetailEntity)
}
