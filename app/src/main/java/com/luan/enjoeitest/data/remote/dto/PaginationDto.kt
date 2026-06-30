package com.luan.enjoeitest.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PaginationDto(
    @SerialName("total_entries") val totalEntries: Int,
    @SerialName("page_size") val pageSize: Int,
    @SerialName("current_page") val currentPage: Int,
    @SerialName("prev_page") val prevPage: Int? = null,
    @SerialName("next_page") val nextPage: Int? = null
)
