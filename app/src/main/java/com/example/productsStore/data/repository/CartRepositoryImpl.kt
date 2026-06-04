package com.example.productsStore.data.repository

import com.example.productsStore.data.local.dao.CartDao
import com.example.productsStore.data.local.toCartEntity
import com.example.productsStore.data.local.toDomain
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CartRepositoryImpl(
    private val cartDao: CartDao,
) : CartRepository {

    override fun observeCart(): Flow<List<CartItem>> =
        cartDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getCartItems(): List<CartItem> =
        cartDao.getAll().map { it.toDomain() }

    override suspend fun addToCart(product: ProductDetail) {
        val existing = cartDao.getByProductId(product.id)
        if (existing != null) {
            cartDao.upsert(existing.copy(quantity = existing.quantity + 1))
        } else {
            cartDao.upsert(product.toCartEntity(quantity = 1))
        }
    }

    override suspend fun clearCart() {
        cartDao.clearAll()
    }
}
