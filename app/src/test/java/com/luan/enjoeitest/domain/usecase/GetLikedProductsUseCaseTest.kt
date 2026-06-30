package com.luan.enjoeitest.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.luan.enjoeitest.core.common.Result
import com.luan.enjoeitest.domain.model.PagedProducts
import com.luan.enjoeitest.domain.model.Product
import com.luan.enjoeitest.domain.repository.ProductRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class GetLikedProductsUseCaseTest {

    private val repository = mockk<ProductRepository>()
    private val useCase = GetLikedProductsUseCase(repository)

    @Test
    fun `forwards page to repository and returns its success result`() = runTest {
        val expected = PagedProducts(items = listOf(product(id = 1L)), nextPage = 2)
        coEvery { repository.getLikedProducts(1) } returns Result.Success(expected)

        val result = useCase(page = 1)

        assertThat(result).isInstanceOf(Result.Success::class.java)
        assertThat((result as Result.Success).data).isSameInstanceAs(expected)
        coVerify(exactly = 1) { repository.getLikedProducts(1) }
    }

    @Test
    fun `propagates repository error without wrapping`() = runTest {
        val failure = Result.Error(IOException("boom"))
        coEvery { repository.getLikedProducts(any()) } returns failure

        val result = useCase(page = 3)

        assertThat(result).isSameInstanceAs(failure)
    }

    @Test
    fun `passes the exact page argument it receives`() = runTest {
        coEvery { repository.getLikedProducts(any()) } returns
            Result.Success(PagedProducts(items = emptyList(), nextPage = null))

        useCase(page = 42)

        coVerify(exactly = 1) { repository.getLikedProducts(42) }
    }

    @Test
    fun `forwards nextPage null (end reached) as Success unchanged`() = runTest {
        val endPage = PagedProducts(items = listOf(product(id = 9L)), nextPage = null)
        coEvery { repository.getLikedProducts(7) } returns Result.Success(endPage)

        val result = useCase(page = 7)

        val data = (result as Result.Success).data
        assertThat(data.nextPage).isNull()
        assertThat(data.items).hasSize(1)
    }

    private fun product(id: Long) = Product(
        id = id,
        title = "produto $id",
        imageUrl = "https://photos.test/public/500x500/img-$id",
        listedPrice = 100.0,
        salePrice = null,
        discountPercent = null
    )
}
