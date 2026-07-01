package com.luan.enjoeitest.data.repository

import com.luan.enjoeitest.core.common.DispatcherProvider
import com.luan.enjoeitest.core.common.Result
import com.luan.enjoeitest.data.remote.api.ProductApi
import com.luan.enjoeitest.data.remote.mapper.ProductMapper
import com.luan.enjoeitest.domain.model.PagedProducts
import com.luan.enjoeitest.domain.repository.ProductRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext

class ProductRepositoryImpl(
    private val api: ProductApi,
    private val mapper: ProductMapper,
    private val dispatchers: DispatcherProvider
) : ProductRepository {

    override suspend fun getLikedProducts(page: Int): Result<PagedProducts> = withContext(dispatchers.io) {
        try {
            Result.Success(mapper.toDomain(api.getLikedProducts(page)))
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            Result.Error(throwable)
        }
    }
}
