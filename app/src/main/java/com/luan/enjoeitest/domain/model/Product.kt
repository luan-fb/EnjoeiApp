package com.luan.enjoeitest.domain.model

data class Product(
    val id: Long,
    val title: String,
    val imageUrl: String,
    val listedPrice: Double,
    val salePrice: Double?,
    val discountPercent: Int?
)
