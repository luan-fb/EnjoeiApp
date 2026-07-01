package com.luan.enjoeitest.presentation.products.state

import androidx.compose.runtime.Immutable
import com.luan.enjoeitest.domain.model.Product
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class ProductListUiState(
    val isInitialLoading: Boolean = false,
    val isLoadingNextPage: Boolean = false,
    val isError: Boolean = false,
    val pageError: Boolean = false,
    val endReached: Boolean = false,
    val query: String = "",
    val items: ImmutableList<Product> = persistentListOf()
) {
    val isSearchEmpty: Boolean
        get() = query.isNotBlank() && items.isEmpty() && !isInitialLoading
}
