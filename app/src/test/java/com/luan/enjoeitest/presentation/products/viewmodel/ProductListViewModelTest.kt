package com.luan.enjoeitest.presentation.products.viewmodel

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.luan.enjoeitest.core.common.Result
import com.luan.enjoeitest.domain.model.PagedProducts
import com.luan.enjoeitest.domain.model.Product
import com.luan.enjoeitest.domain.usecase.GetLikedProductsUseCase
import com.luan.enjoeitest.testutil.TestDispatcherProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ProductListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val dispatchers = TestDispatcherProvider(testDispatcher)
    private val useCase = mockk<GetLikedProductsUseCase>()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ---------- Carga inicial ----------

    @Test
    fun `initial load success exposes items and clears loading`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L), product(2L)), nextPage = 2)
        )

        val vm = newViewModel()
        advanceUntilIdle()

        val s = vm.uiState.value
        assertThat(s.isInitialLoading).isFalse()
        assertThat(s.isError).isFalse()
        assertThat(s.items.map { it.id }).containsExactly(1L, 2L).inOrder()
        assertThat(s.endReached).isFalse()
    }

    @Test
    fun `initial state is isInitialLoading=true before use case completes`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(PagedProducts(emptyList(), nextPage = null))

        val vm = newViewModel()
        // do not advance yet
        assertThat(vm.uiState.value.isInitialLoading).isTrue()

        advanceUntilIdle()
        assertThat(vm.uiState.value.isInitialLoading).isFalse()
    }

    @Test
    fun `initial load error sets isError and clears loading`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Error(IOException("boom"))

        val vm = newViewModel()
        advanceUntilIdle()

        val s = vm.uiState.value
        assertThat(s.isError).isTrue()
        assertThat(s.isInitialLoading).isFalse()
        assertThat(s.items).isEmpty()
    }

    @Test
    fun `retry after initial error re-fetches page 1 and emits success`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returnsMany listOf(
            Result.Error(IOException("boom")),
            Result.Success(PagedProducts(items = listOf(product(7L)), nextPage = null))
        )

        val vm = newViewModel()
        advanceUntilIdle()
        assertThat(vm.uiState.value.isError).isTrue()

        vm.retry()
        advanceUntilIdle()

        val s = vm.uiState.value
        assertThat(s.isError).isFalse()
        assertThat(s.items.map { it.id }).containsExactly(7L)
        coVerify(exactly = 2) { useCase(1) }
    }

    @Test
    fun `retry is no-op when not in error state`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = 2)
        )

        val vm = newViewModel()
        advanceUntilIdle()

        vm.retry()
        advanceUntilIdle()

        coVerify(exactly = 1) { useCase(1) }
    }

    // ---------- Paginação ----------

    @Test
    fun `loadNextPage appends items and updates cursor`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L), product(2L)), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            PagedProducts(items = listOf(product(3L), product(4L)), nextPage = 3)
        )

        val vm = newViewModel()
        advanceUntilIdle()

        vm.loadNextPage()
        advanceUntilIdle()

        val s = vm.uiState.value
        assertThat(s.items.map { it.id }).containsExactly(1L, 2L, 3L, 4L).inOrder()
        assertThat(s.endReached).isFalse()
        assertThat(s.isLoadingNextPage).isFalse()
    }

    @Test
    fun `loadNextPage dedups items by id across pages`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L), product(2L)), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            // id 2 repete (offset mutável no servidor)
            PagedProducts(items = listOf(product(2L), product(3L)), nextPage = 3)
        )

        val vm = newViewModel()
        advanceUntilIdle()
        vm.loadNextPage()
        advanceUntilIdle()

        val s = vm.uiState.value
        assertThat(s.items.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()
    }

    @Test
    fun `endReached becomes true when server returns null next_page`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            PagedProducts(items = listOf(product(2L)), nextPage = null)
        )

        val vm = newViewModel()
        advanceUntilIdle()
        vm.loadNextPage()
        advanceUntilIdle()

        assertThat(vm.uiState.value.endReached).isTrue()
    }

    @Test
    fun `loadNextPage is no-op when endReached`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = null)
        )

        val vm = newViewModel()
        advanceUntilIdle()
        assertThat(vm.uiState.value.endReached).isTrue()

        vm.loadNextPage()
        advanceUntilIdle()

        coVerify(exactly = 1) { useCase(any()) } // só a carga inicial
    }

    @Test
    fun `loadNextPage is no-op while a page is already loading`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            PagedProducts(items = listOf(product(2L)), nextPage = 3)
        )

        val vm = newViewModel()
        advanceUntilIdle()

        vm.loadNextPage()
        vm.loadNextPage()
        vm.loadNextPage()
        advanceUntilIdle()

        coVerify(exactly = 1) { useCase(2) }
    }

    // ---------- Erro de paginação ----------

    @Test
    fun `pagination error sets pageError, clears loading, preserves cursor`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Error(IOException("network"))

        val vm = newViewModel()
        advanceUntilIdle()
        vm.loadNextPage()
        advanceUntilIdle()

        val s = vm.uiState.value
        assertThat(s.pageError).isTrue()
        assertThat(s.isLoadingNextPage).isFalse()
        assertThat(s.items.map { it.id }).containsExactly(1L) // não muda
        assertThat(s.endReached).isFalse()
    }

    @Test
    fun `retry of page after error re-fetches same cursor, clears pageError and appends`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = 2)
        )
        coEvery { useCase(2) } returnsMany listOf(
            Result.Error(IOException("boom")),
            Result.Success(PagedProducts(items = listOf(product(2L)), nextPage = 3))
        )

        val vm = newViewModel()
        advanceUntilIdle()

        vm.loadNextPage() // falha
        advanceUntilIdle()
        assertThat(vm.uiState.value.pageError).isTrue()

        vm.loadNextPage() // retry
        advanceUntilIdle()

        val s = vm.uiState.value
        assertThat(s.pageError).isFalse()
        assertThat(s.items.map { it.id }).containsExactly(1L, 2L).inOrder()
        coVerify(exactly = 2) { useCase(2) } // mesmo cursor
    }

    // ---------- Busca local ----------

    @Test
    fun `search filters normalized (case and accents insensitive) after debounce`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(
                items = listOf(
                    product(1L, title = "Vestido Ágatha"),
                    product(2L, title = "Calça Jeans"),
                    product(3L, title = "AGATHA acessório")
                ),
                nextPage = 2
            )
        )

        val vm = newViewModel()
        advanceUntilIdle()

        vm.onQueryChange("agatha")
        advanceTimeBy(301)
        advanceUntilIdle()

        val s = vm.uiState.value
        assertThat(s.query).isEqualTo("agatha")
        assertThat(s.items.map { it.id }).containsExactly(1L, 3L).inOrder()
    }

    @Test
    fun `search debounce holds emission until 300ms quiet period`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L, title = "vestido")), nextPage = null)
        )

        val vm = newViewModel()
        advanceUntilIdle()

        vm.uiState.test {
            // descarta estado pós carga inicial
            skipItems(1)

            vm.onQueryChange("v")
            advanceTimeBy(100)
            expectNoEvents()

            vm.onQueryChange("ve")
            advanceTimeBy(100)
            expectNoEvents()

            vm.onQueryChange("ves")
            advanceTimeBy(299)
            expectNoEvents()

            advanceTimeBy(2) // total 301ms desde "ves"
            val s = awaitItem()
            assertThat(s.query).isEqualTo("ves")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `query without matches sets isSearchEmpty true`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L, title = "vestido")), nextPage = null)
        )

        val vm = newViewModel()
        advanceUntilIdle()

        vm.onQueryChange("xyznotfound")
        advanceTimeBy(301)
        advanceUntilIdle()

        val s = vm.uiState.value
        assertThat(s.items).isEmpty()
        assertThat(s.isSearchEmpty).isTrue()
    }

    @Test
    fun `loadNextPage is no-op while query is not blank`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L, title = "vestido")), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            PagedProducts(items = emptyList(), nextPage = null)
        )

        val vm = newViewModel()
        advanceUntilIdle()

        vm.onQueryChange("vest")
        advanceTimeBy(301)
        advanceUntilIdle()

        vm.loadNextPage()
        advanceUntilIdle()

        coVerify(exactly = 0) { useCase(2) }
    }

    @Test
    fun `clearing query resumes pagination from preserved cursor`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            PagedProducts(items = listOf(product(2L)), nextPage = 3)
        )

        val vm = newViewModel()
        advanceUntilIdle()

        vm.onQueryChange("foo")
        advanceTimeBy(301)
        advanceUntilIdle()

        vm.loadNextPage() // pausado pela busca
        advanceUntilIdle()
        coVerify(exactly = 0) { useCase(2) }

        vm.onQueryChange("")
        advanceTimeBy(301)
        advanceUntilIdle()

        vm.loadNextPage() // agora retoma do nextPage=2
        advanceUntilIdle()

        coVerify(exactly = 1) { useCase(2) }
        assertThat(vm.uiState.value.items.map { it.id }).containsExactly(1L, 2L).inOrder()
    }

    // ---------- helpers ----------

    private fun newViewModel() = ProductListViewModel(useCase, dispatchers)

    private fun product(id: Long, title: String = "produto $id") = Product(
        id = id,
        title = title,
        imageUrl = "https://photos.test/public/500x500/img-$id",
        listedPrice = 100.0,
        salePrice = null,
        discountPercent = null
    )
}
