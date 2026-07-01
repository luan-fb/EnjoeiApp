package com.luan.enjoeitest.data.repository

import com.google.common.truth.Truth.assertThat
import com.luan.enjoeitest.core.common.Result
import com.luan.enjoeitest.data.remote.ImageUrlBuilder
import com.luan.enjoeitest.data.remote.api.ProductApi
import com.luan.enjoeitest.data.remote.dto.PaginationDto
import com.luan.enjoeitest.data.remote.dto.PriceDto
import com.luan.enjoeitest.data.remote.dto.ProductDto
import com.luan.enjoeitest.data.remote.dto.ProductsResponseDto
import com.luan.enjoeitest.data.remote.mapper.ProductMapper
import com.luan.enjoeitest.testutil.TestDispatcherProvider
import kotlinx.coroutines.test.StandardTestDispatcher
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class ProductRepositoryImplTest {

    private val testDispatcher = StandardTestDispatcher()
    private val dispatchers = TestDispatcherProvider(testDispatcher)
    private val api = mockk<ProductApi>()
    private val mapper = ProductMapper(ImageUrlBuilder(baseUrl = "https://photos.test/public"))
    private val repository = ProductRepositoryImpl(api, mapper, dispatchers)

    @Test
    fun `returns Success with PagedProducts on api success`() = runTest(testDispatcher) {
        coEvery { api.getLikedProducts(1) } returns response(
            products = listOf(productDto(id = 10L), productDto(id = 11L)),
            nextPage = 2
        )

        val result = repository.getLikedProducts(1)

        assertThat(result).isInstanceOf(Result.Success::class.java)
        val paged = (result as Result.Success).data
        assertThat(paged.items.map { it.id }).containsExactly(10L, 11L).inOrder()
        assertThat(paged.nextPage).isEqualTo(2)
    }

    @Test
    fun `maps next_page null to nextPage null (end reached)`() = runTest(testDispatcher) {
        coEvery { api.getLikedProducts(7) } returns response(
            products = listOf(productDto(id = 1L)),
            nextPage = null
        )

        val result = repository.getLikedProducts(7)

        val paged = (result as Result.Success).data
        assertThat(paged.nextPage).isNull()
    }

    @Test
    fun `returns Error when api throws IOException`() = runTest(testDispatcher) {
        val ioError = IOException("network down")
        coEvery { api.getLikedProducts(1) } throws ioError

        val result = repository.getLikedProducts(1)

        assertThat(result).isInstanceOf(Result.Error::class.java)
        assertThat((result as Result.Error).throwable).isSameInstanceAs(ioError)
    }

    @Test(expected = CancellationException::class)
    fun `rethrows CancellationException instead of wrapping in Error`() = runTest(testDispatcher) {
        coEvery { api.getLikedProducts(1) } throws CancellationException("cancelled")

        repository.getLikedProducts(1)
    }

    private fun response(products: List<ProductDto>, nextPage: Int?) = ProductsResponseDto(
        products = products,
        pagination = PaginationDto(
            totalEntries = 1262,
            pageSize = 40,
            currentPage = 1,
            prevPage = null,
            nextPage = nextPage
        )
    )

    private fun productDto(id: Long = 1L) = ProductDto(
        id = id,
        title = "produto $id",
        imagePublicId = "img-$id",
        price = PriceDto(listed = 100.0, sale = null)
    )
}
