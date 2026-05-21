package com.example.productsStore.di

import android.content.Context
import androidx.room.Room
import com.example.productsStore.data.local.AppDatabase

object DatabaseModule {

    @Volatile
    private var database: AppDatabase? = null

    fun database(context: Context): AppDatabase =
        database ?: synchronized(this) {
            database ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "products_store.db",
            )
                .fallbackToDestructiveMigration()
                .build()
                .also { database = it }
        }
}
