package com.luan.enjoeitest.domain.model

data class PagedProducts(
    val items: List<Product>,
    val nextPage: Int?
)
