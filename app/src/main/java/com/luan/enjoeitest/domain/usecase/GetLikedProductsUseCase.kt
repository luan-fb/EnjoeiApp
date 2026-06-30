package com.luan.enjoeitest.domain.usecase

import com.luan.enjoeitest.core.common.Result
import com.luan.enjoeitest.domain.model.PagedProducts
import com.luan.enjoeitest.domain.repository.ProductRepository

class GetLikedProductsUseCase(private val repository: ProductRepository) {

    suspend operator fun invoke(page: Int): Result<PagedProducts> =
        repository.getLikedProducts(page)
}