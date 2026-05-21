package com.example.productsStore.data.repository

import com.example.productsStore.data.local.dao.ProductDetailDao
import com.example.productsStore.data.local.toDomain
import com.example.productsStore.data.local.toEntity
import com.example.productsStore.data.mapper.toDomain
import com.example.productsStore.data.remote.ProductsApiService
import com.example.productsStore.domain.model.ProductDetailResult
import com.example.productsStore.domain.model.ProductsPage
import com.example.productsStore.domain.repository.ProductsRepository
import kotlin.coroutines.cancellation.CancellationException

class ProductsRepositoryImpl(
    private val api: ProductsApiService,
    private val productDetailDao: ProductDetailDao,
    private val nowMillis: () -> Long = { System.currentTimeMillis() },
) : ProductsRepository {

    override suspend fun getProductsPage(skip: Int, limit: Int): ProductsPage {
        val page = api.getProducts(
            limit = limit,
            skip = skip,
            select = SELECT_LIST_FIELDS,
        )
        return ProductsPage(
            items = page.products.map { it.toDomain() },
            total = page.total,
        )
    }

    override suspend fun getProductById(id: Int): ProductDetailResult {
        val now = nowMillis()
        val cached = productDetailDao.getById(id)

        if (cached != null && ProductDetailCachePolicy.isFresh(cached.cachedAt, now)) {
            return ProductDetailResult(product = cached.toDomain(), isStale = false)
        }

        return try {
            val fromNetwork = api.getProduct(id).toDomain()
            productDetailDao.upsert(fromNetwork.toEntity(cachedAt = now))
            ProductDetailResult(product = fromNetwork, isStale = false)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            if (cached != null) {
                ProductDetailResult(product = cached.toDomain(), isStale = true)
            } else {
                throw NetworkProductDetailException()
            }
        }
    }

    companion object {
        const val SELECT_LIST_FIELDS = "id,title,price,brand"
    }
}

class NetworkProductDetailException : Exception()
