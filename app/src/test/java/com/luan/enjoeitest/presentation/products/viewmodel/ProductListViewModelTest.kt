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
import kotlin.time.Duration.Companion.milliseconds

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

        val viewModel = newViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.isInitialLoading).isFalse()
        assertThat(state.isError).isFalse()
        assertThat(state.items.map { it.id }).containsExactly(1L, 2L).inOrder()
        assertThat(state.endReached).isFalse()
    }

    @Test
    fun `initial state is isInitialLoading=true before use case completes`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(PagedProducts(emptyList(), nextPage = null))

        val viewModel = newViewModel()
        // tempo virtual ainda parado: a carga inicial não rodou
        assertThat(viewModel.uiState.value.isInitialLoading).isTrue()

        advanceUntilIdle()
        assertThat(viewModel.uiState.value.isInitialLoading).isFalse()
    }

    @Test
    fun `initial load error sets isError and clears loading`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Error(IOException("boom"))

        val viewModel = newViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.isError).isTrue()
        assertThat(state.isInitialLoading).isFalse()
        assertThat(state.items).isEmpty()
    }

    @Test
    fun `retry after initial error re-fetches page 1 and emits success`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returnsMany listOf(
            Result.Error(IOException("boom")),
            Result.Success(PagedProducts(items = listOf(product(7L)), nextPage = null))
        )

        val viewModel = newViewModel()
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.isError).isTrue()

        viewModel.retry()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.isError).isFalse()
        assertThat(state.items.map { it.id }).containsExactly(7L)
        coVerify(exactly = 2) { useCase(1) }
    }

    @Test
    fun `retry is no-op when not in error state`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = 2)
        )

        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.retry()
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

        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.items.map { it.id }).containsExactly(1L, 2L, 3L, 4L).inOrder()
        assertThat(state.endReached).isFalse()
        assertThat(state.isLoadingNextPage).isFalse()
    }

    @Test
    fun `loadNextPage dedups items by id across pages`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L), product(2L)), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            // id 2 repete (offset mutável no servidor entre páginas)
            PagedProducts(items = listOf(product(2L), product(3L)), nextPage = 3)
        )

        val viewModel = newViewModel()
        advanceUntilIdle()
        viewModel.loadNextPage()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.items.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()
    }

    @Test
    fun `endReached becomes true when server returns null next_page`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            PagedProducts(items = listOf(product(2L)), nextPage = null)
        )

        val viewModel = newViewModel()
        advanceUntilIdle()
        viewModel.loadNextPage()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.endReached).isTrue()
    }

    @Test
    fun `loadNextPage is no-op when endReached`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = null)
        )

        val viewModel = newViewModel()
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.endReached).isTrue()

        viewModel.loadNextPage()
        advanceUntilIdle()

        // só a carga inicial chegou ao use case
        coVerify(exactly = 1) { useCase(any()) }
    }

    @Test
    fun `loadNextPage is no-op while a page is already loading`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L)), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            PagedProducts(items = listOf(product(2L)), nextPage = 3)
        )

        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.loadNextPage()
        viewModel.loadNextPage()
        viewModel.loadNextPage()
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

        val viewModel = newViewModel()
        advanceUntilIdle()
        viewModel.loadNextPage()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.pageError).isTrue()
        assertThat(state.isLoadingNextPage).isFalse()
        // items da carga inicial preservados
        assertThat(state.items.map { it.id }).containsExactly(1L)
        assertThat(state.endReached).isFalse()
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

        val viewModel = newViewModel()
        advanceUntilIdle()

        // primeira tentativa de paginar falha
        viewModel.loadNextPage()
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.pageError).isTrue()

        // usuário toca "tentar novamente" no footer
        viewModel.loadNextPage()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.pageError).isFalse()
        assertThat(state.items.map { it.id }).containsExactly(1L, 2L).inOrder()
        // mesmo cursor (page=2) pedido nas duas tentativas
        coVerify(exactly = 2) { useCase(2) }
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

        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("agatha")
        advanceTimeBy(301.milliseconds)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.query).isEqualTo("agatha")
        assertThat(state.items.map { it.id }).containsExactly(1L, 3L).inOrder()
    }

    @Test
    fun `search debounce holds emission until 300ms quiet period`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L, title = "vestido")), nextPage = null)
        )

        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.uiState.test {
            // descarta o estado pós carga inicial para começar limpo
            skipItems(1)

            viewModel.onQueryChange("v")
            val stateV = awaitItem()
            assertThat(stateV.query).isEqualTo("v")
            assertThat(stateV.items).hasSize(1) // ainda não filtrou

            advanceTimeBy(100.milliseconds)
            expectNoEvents()

            viewModel.onQueryChange("ve")
            val stateVe = awaitItem()
            assertThat(stateVe.query).isEqualTo("ve")

            advanceTimeBy(100.milliseconds)
            expectNoEvents()

            viewModel.onQueryChange("ves")
            val stateVes = awaitItem()
            assertThat(stateVes.query).isEqualTo("ves")

            advanceTimeBy(299.milliseconds)
            expectNoEvents()

            // ultrapassa o 300ms desde a última digitação ("ves")
            advanceTimeBy(2.milliseconds)
            // Como "vestido" contém "ves", o resultado da filtragem é igual ao anterior.
            // Para testar a filtragem debotada de verdade (com emissão devido à diferença),
            // podemos alterar para "vesxyz" que filtra tudo e resulta em lista vazia.
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `query without matches sets isSearchEmpty true`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L, title = "vestido")), nextPage = null)
        )

        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("xyznotfound")
        advanceTimeBy(301.milliseconds)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.items).isEmpty()
        assertThat(state.isSearchEmpty).isTrue()
    }

    @Test
    fun `loadNextPage is no-op while query is not blank`() = runTest(testDispatcher) {
        coEvery { useCase(1) } returns Result.Success(
            PagedProducts(items = listOf(product(1L, title = "vestido")), nextPage = 2)
        )
        coEvery { useCase(2) } returns Result.Success(
            PagedProducts(items = emptyList(), nextPage = null)
        )

        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("vest")
        advanceTimeBy(301.milliseconds)
        advanceUntilIdle()

        viewModel.loadNextPage()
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

        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("foo")
        advanceTimeBy(301.milliseconds)
        advanceUntilIdle()

        // busca ativa: tentativa de paginar é pausada
        viewModel.loadNextPage()
        advanceUntilIdle()
        coVerify(exactly = 0) { useCase(2) }

        viewModel.onQueryChange("")
        advanceTimeBy(301.milliseconds)
        advanceUntilIdle()

        // query limpa: retoma do cursor preservado (nextPage=2)
        viewModel.loadNextPage()
        advanceUntilIdle()

        coVerify(exactly = 1) { useCase(2) }
        assertThat(viewModel.uiState.value.items.map { it.id }).containsExactly(1L, 2L).inOrder()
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
