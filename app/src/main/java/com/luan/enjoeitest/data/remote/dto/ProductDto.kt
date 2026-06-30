package com.luan.enjoeitest.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: Long,
    val title: String,
    @SerialName("image_public_id") val imagePublicId: String,
    val price: PriceDto
)
