package com.example.productsstore.data

import com.example.productsstore.data.remote.ProductsApiService
import com.example.productsstore.data.remote.dto.ProductDetailDto
import com.example.productsstore.data.remote.dto.ProductSummaryDto

class ProductRepository(
    private val api: ProductsApiService = NetworkModule.api,
) {

    suspend fun fetchProductPage(skip: Int, limit: Int): ProductPageResult {
        val page = api.getProducts(
            limit = limit,
            skip = skip,
            select = SELECT_LIST_FIELDS,
        )
        return ProductPageResult(
            items = page.products,
            total = page.total,
        )
    }

    suspend fun fetchProduct(id: Int): ProductDetailDto = api.getProduct(id)

    companion object {
        const val SELECT_LIST_FIELDS = "id,title,price,brand"
    }
}

data class ProductPageResult(
    val items: List<ProductSummaryDto>,
    val total: Int,
)
