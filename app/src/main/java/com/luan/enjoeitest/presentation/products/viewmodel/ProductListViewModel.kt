package com.luan.enjoeitest.presentation.products.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luan.enjoeitest.core.common.DispatcherProvider
import com.luan.enjoeitest.core.common.Result
import com.luan.enjoeitest.core.common.normalizeForSearch
import com.luan.enjoeitest.domain.model.PagedProducts
import com.luan.enjoeitest.domain.model.Product
import com.luan.enjoeitest.domain.usecase.GetLikedProductsUseCase
import com.luan.enjoeitest.presentation.products.state.ProductListUiState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class ProductListViewModel(
    private val getLikedProducts: GetLikedProductsUseCase,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState(isInitialLoading = true))
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    private var allItems: List<Product> = emptyList()
    private var nextPage: Int? = null

    private val queryFlow = MutableStateFlow("")

    init {
        observeQuery()
        loadInitial()
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        queryFlow.value = query
    }

    fun retry() {
        if (!_uiState.value.isError) return
        loadInitial()
    }

    fun loadNextPage() {
        val cursor = nextPage ?: return
        val state = _uiState.value
        if (state.isLoadingNextPage || state.endReached || state.query.isNotBlank()) return

        _uiState.update { it.copy(isLoadingNextPage = true, pageError = false) }
        viewModelScope.launch(dispatchers.main) {
            when (val result = getLikedProducts(cursor)) {
                is Result.Success -> applyPageSuccess(result.data)
                is Result.Error -> _uiState.update {
                    it.copy(isLoadingNextPage = false, pageError = true)
                }
            }
        }
    }

    private fun loadInitial() {
        _uiState.update { it.copy(isInitialLoading = true, isError = false) }
        viewModelScope.launch(dispatchers.main) {
            when (val result = getLikedProducts(INITIAL_PAGE)) {
                is Result.Success -> applyInitialSuccess(result.data)
                is Result.Error -> _uiState.update {
                    it.copy(isInitialLoading = false, isError = true)
                }
            }
        }
    }

    private fun applyInitialSuccess(page: PagedProducts) {
        allItems = page.items
        nextPage = page.nextPage
        _uiState.update {
            it.copy(
                isInitialLoading = false,
                isError = false,
                endReached = page.nextPage == null,
                items = filter(allItems, it.query)
            )
        }
    }

    private fun applyPageSuccess(page: PagedProducts) {
        val merged = (allItems + page.items).distinctBy { it.id }
        allItems = merged
        nextPage = page.nextPage
        _uiState.update {
            it.copy(
                isLoadingNextPage = false,
                pageError = false,
                endReached = page.nextPage == null,
                items = filter(merged, it.query)
            )
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeQuery() {
        queryFlow
            .debounce(SEARCH_DEBOUNCE_MS.milliseconds)
            .distinctUntilChanged()
            .mapLatest { query ->
                val filtered = withContext(dispatchers.default) {
                    filter(allItems, query)
                }
                filtered
            }
            .onEach { filteredItems ->
                _uiState.update { it.copy(items = filteredItems) }
            }
            .launchIn(viewModelScope)
    }

    private fun filter(items: List<Product>, query: String): ImmutableList<Product> {
        val list = if (query.isBlank()) {
            items
        } else {
            val needle = query.normalizeForSearch()
            items.filter { it.title.normalizeForSearch().contains(needle) }
        }
        return list.toImmutableList()
    }

    private companion object {
        const val INITIAL_PAGE = 1
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
