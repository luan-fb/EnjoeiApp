package com.luan.enjoeitest.presentation.products.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luan.enjoeitest.core.ui.components.EnjoeiHeader
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme
import com.luan.enjoeitest.presentation.products.components.LoadingGrid
import com.luan.enjoeitest.presentation.products.components.ProductGrid
import com.luan.enjoeitest.presentation.products.state.ProductListUiState
import com.luan.enjoeitest.presentation.products.viewmodel.ProductListViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProductListScreen(viewModel: ProductListViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProductListContent(
        state = state,
        onLoadMore = viewModel::loadNextPage
    )
}

@Composable
private fun ProductListContent(
    state: ProductListUiState,
    onLoadMore: () -> Unit
) {
    Scaffold(topBar = { EnjoeiHeader() }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isInitialLoading -> LoadingGrid()
                else -> ProductGrid(
                    items = state.items,
                    isLoadingNextPage = state.isLoadingNextPage,
                    onLoadMore = onLoadMore
                )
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
            onLoadMore = {}
        )
    }
}
