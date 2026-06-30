package com.luan.enjoeitest.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProductsResponseDto(
    val products: List<ProductDto>,
    val pagination: PaginationDto
)
