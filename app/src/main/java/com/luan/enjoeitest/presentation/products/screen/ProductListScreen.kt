package com.luan.enjoeitest.presentation.products.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luan.enjoeitest.core.ui.components.EnjoeiHeader
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme
import com.luan.enjoeitest.domain.model.Product
import com.luan.enjoeitest.presentation.products.components.ErrorState
import com.luan.enjoeitest.presentation.products.components.LoadingGrid
import com.luan.enjoeitest.presentation.products.components.ProductGrid
import com.luan.enjoeitest.presentation.products.components.SearchBar
import com.luan.enjoeitest.presentation.products.components.SearchEmptyState
import com.luan.enjoeitest.presentation.products.state.ProductListUiState
import com.luan.enjoeitest.presentation.products.viewmodel.ProductListViewModel
import org.koin.androidx.compose.koinViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

@Composable
fun ProductListScreen(viewModel: ProductListViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProductListContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onLoadMore = viewModel::loadNextPage,
        onRetryInitial = viewModel::retry,
        onRetryNextPage = viewModel::loadNextPage
    )
}

@Composable
internal fun ProductListContent(
    state: ProductListUiState,
    onQueryChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetryInitial: () -> Unit,
    onRetryNextPage: () -> Unit
) {
    Scaffold(topBar = { EnjoeiHeader() }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            SearchBar(
                query = state.query,
                onQueryChange = onQueryChange,
                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)
            )
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isInitialLoading -> LoadingGrid()
                    state.isError -> ErrorState(onRetry = onRetryInitial)
                    state.isSearchEmpty -> SearchEmptyState(
                        onClearSearch = { onQueryChange("") }
                    )
                    else -> ProductGrid(
                        items = state.items,
                        isLoadingNextPage = state.isLoadingNextPage,
                        pageError = state.pageError,
                        onLoadMore = onLoadMore,
                        onRetryNextPage = onRetryNextPage
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductListLoadingPreview() {
    EnjoeiTheme {
        ProductListContent(
            state = ProductListUiState(isInitialLoading = true),
            onQueryChange = {},
            onLoadMore = {},
            onRetryInitial = {},
            onRetryNextPage = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductListErrorPreview() {
    EnjoeiTheme {
        ProductListContent(
            state = ProductListUiState(isError = true),
            onQueryChange = {},
            onLoadMore = {},
            onRetryInitial = {},
            onRetryNextPage = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductListSearchEmptyPreview() {
    EnjoeiTheme {
        ProductListContent(
            state = ProductListUiState(
                query = "gato",
                items = persistentListOf()
            ),
            onQueryChange = {},
            onLoadMore = {},
            onRetryInitial = {},
            onRetryNextPage = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductListLoadedPreview() {
    EnjoeiTheme {
        ProductListContent(
            state = ProductListUiState(
                items = List(4) { index ->
                    Product(
                        id = index.toLong(),
                        title = "produto $index",
                        imageUrl = "",
                        listedPrice = 80.0,
                        salePrice = if (index % 2 == 0) 56.0 else null,
                        discountPercent = if (index % 2 == 0) 30 else null
                    )
                }.toImmutableList()
            ),
            onQueryChange = {},
            onLoadMore = {},
            onRetryInitial = {},
            onRetryNextPage = {}
        )
    }
}
