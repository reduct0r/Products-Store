package com.example.productsStore.data.repository

import com.example.productsStore.data.mapper.toDomain
import com.example.productsStore.data.remote.ProductsApiService
import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.domain.model.ProductsPage
import com.example.productsStore.domain.repository.ProductsRepository

class ProductsRepositoryImpl(
    private val api: ProductsApiService,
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

    override suspend fun getProductById(id: Int): ProductDetail =
        api.getProduct(id).toDomain()

    companion object {
        const val SELECT_LIST_FIELDS = "id,title,price,brand"
    }
}
