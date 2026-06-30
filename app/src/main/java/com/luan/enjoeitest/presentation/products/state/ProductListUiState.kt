package com.luan.enjoeitest.presentation.products.state

import androidx.compose.runtime.Immutable
import com.luan.enjoeitest.domain.model.Product

@Immutable
data class ProductListUiState(
    val isInitialLoading: Boolean = false,
    val isLoadingNextPage: Boolean = false,
    val isError: Boolean = false,
    val pageError: Boolean = false,
    val endReached: Boolean = false,
    val query: String = "",
    val items: List<Product> = emptyList()
) {
    val isSearchEmpty: Boolean
        get() = query.isNotBlank() && items.isEmpty() && !isInitialLoading
}
