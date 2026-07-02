package com.luan.enjoeitest.presentation.products.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.luan.enjoeitest.core.ui.components.ShimmerBox
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme

private const val SKELETON_COUNT = 8

const val LoadingGridTestTag = "loading_grid"

@Composable
fun LoadingGrid(modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false,
        modifier = modifier.testTag(LoadingGridTestTag)
    ) {
        items(count = SKELETON_COUNT) { SkeletonCard() }
    }
}

@Composable
private fun SkeletonCard() {
    ShimmerBox(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(3.dp))
    )
}

@Preview(showBackground = true)
@Composable
private fun LoadingGridPreview() {
    EnjoeiTheme { LoadingGrid() }
}
