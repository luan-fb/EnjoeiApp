package com.luan.enjoeitest.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PriceDto(
    val listed: Double,
    val sale: Double? = null
)
