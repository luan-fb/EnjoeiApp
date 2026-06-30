package com.luan.enjoeitest.data.remote.api

import com.luan.enjoeitest.data.remote.dto.ProductsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ProductApi {

    @GET("users/enjoei-pro/products/liked")
    suspend fun getLikedProducts(@Query("page") page: Int): ProductsResponseDto
}
