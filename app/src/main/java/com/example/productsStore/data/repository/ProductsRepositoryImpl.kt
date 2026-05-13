package com.example.productsstore.data.repository

import com.example.productsstore.data.mapper.toDomain
import com.example.productsstore.data.remote.ProductsApiService
import com.example.productsstore.domain.model.ProductDetail
import com.example.productsstore.domain.model.ProductsPage
import com.example.productsstore.domain.repository.ProductsRepository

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
