package com.example.productsstore.data.remote

import com.example.productsstore.data.remote.dto.ProductDetailDto
import com.example.productsstore.data.remote.dto.ProductsPageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductsApiService {

    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int,
        @Query("skip") skip: Int,
        @Query("select") select: String,
    ): ProductsPageDto

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): ProductDetailDto
}
