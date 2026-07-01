package com.luan.enjoeitest.presentation.products.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.luan.enjoeitest.R
import com.luan.enjoeitest.core.ui.theme.EnjoeiBrandPurple
import com.luan.enjoeitest.core.ui.theme.EnjoeiMuted
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme
import com.luan.enjoeitest.core.ui.theme.MontserratFontFamily
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import com.luan.enjoeitest.domain.model.Product
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

private const val PREFETCH_DISTANCE = 4

@Composable
fun ProductGrid(
    items: ImmutableList<Product>,
    isLoadingNextPage: Boolean,
    pageError: Boolean,
    onLoadMore: () -> Unit,
    onRetryNextPage: () -> Unit,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState()
) {
    ReachedEndEffect(
        gridState = gridState,
        totalItems = items.size,
        onReached = onLoadMore
    )

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
    ) {
        items(
            count = items.size,
            key = { index -> items[index].id }
        ) { index ->
            ProductCard(product = items[index])
        }
        when {
            pageError -> item(span = { GridItemSpan(maxLineSpan) }) {
                PageErrorFooter(onRetry = onRetryNextPage)
            }
            isLoadingNextPage -> item(span = { GridItemSpan(maxLineSpan) }) {
                PageLoadingFooter()
            }
        }
    }
}

@Composable
private fun PageLoadingFooter() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = EnjoeiBrandPurple)
    }
}

@Composable
private fun PageErrorFooter(onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(id = R.string.load_more_error),
            style = TextStyle(
                fontFamily = MontserratFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp
            ),
            color = EnjoeiMuted
        )
        Text(
            text = stringResource(id = R.string.try_again),
            style = TextStyle(
                fontFamily = MontserratFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            ),
            color = EnjoeiBrandPurple,
            modifier = Modifier
                .padding(start = 8.dp)
                .clickable { onRetry() }
        )
    }
}

@Composable
private fun ReachedEndEffect(
    gridState: LazyGridState,
    totalItems: Int,
    onReached: () -> Unit
) {
    val shouldLoadMore = remember(gridState, totalItems) {
        derivedStateOf {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            totalItems > 0 && lastVisible >= totalItems - 1 - PREFETCH_DISTANCE
        }
    }
    LaunchedEffect(gridState, totalItems) {
        snapshotFlow { shouldLoadMore.value }
            .distinctUntilChanged()
            .filter { it }
            .collect { onReached() }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductGridPreview() {
    EnjoeiTheme {
        ProductGrid(
            items = List(6) { index ->
                Product(
                    id = index.toLong(),
                    title = "produto $index",
                    imageUrl = "",
                    listedPrice = 80.0,
                    salePrice = if (index % 2 == 0) 56.0 else null,
                    discountPercent = if (index % 2 == 0) 30 else null
                )
            }.toImmutableList(),
            isLoadingNextPage = false,
            pageError = false,
            onLoadMore = {},
            onRetryNextPage = {}
        )
    }
}
