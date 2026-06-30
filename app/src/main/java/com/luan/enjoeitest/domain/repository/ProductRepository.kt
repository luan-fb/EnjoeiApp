package com.luan.enjoeitest.domain.repository

import com.luan.enjoeitest.core.common.Result
import com.luan.enjoeitest.domain.model.PagedProducts

interface ProductRepository {
    suspend fun getLikedProducts(page: Int): Result<PagedProducts>
}
