package com.luan.enjoeitest.presentation.products

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme
import com.luan.enjoeitest.domain.model.Product
import com.luan.enjoeitest.presentation.products.components.LoadingGridTestTag
import com.luan.enjoeitest.presentation.products.components.SearchFieldTestTag
import com.luan.enjoeitest.presentation.products.screen.ProductListContent
import com.luan.enjoeitest.presentation.products.state.ProductListUiState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.junit.Rule
import org.junit.Test

class ProductListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun initialLoading_showsLoadingGrid_andDoesNotShowError() {
        setContent(ProductListUiState(isInitialLoading = true))

        composeRule.onNodeWithTag(LoadingGridTestTag).assertIsDisplayed()
        composeRule.onNodeWithText("ops, algo deu errado").assertDoesNotExist()
    }

    @Test
    fun contentSuccess_showsProductsAndHidesLoading() {
        val products = List(3) { index ->
            Product(
                id = index.toLong(),
                title = "produto teste $index",
                imageUrl = "",
                listedPrice = 80.0,
                salePrice = null,
                discountPercent = null
            )
        }.toImmutableList()

        setContent(ProductListUiState(items = products))

        composeRule.onNodeWithTag(LoadingGridTestTag).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("produto teste 0").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("produto teste 1").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("produto teste 2").assertIsDisplayed()
    }

    @Test
    fun searchEmpty_showsEmptyStateWithClearButton() {
        setContent(
            ProductListUiState(
                query = "gato",
                items = persistentListOf()
            )
        )

        composeRule.onNodeWithText("ué, não encontramos\nnadinha").assertIsDisplayed()
        composeRule.onAllNodesWithText("limpar busca").assertCountAtLeastOne()
    }

    @Test
    fun initialError_showsErrorStateWithRetryButton() {
        setContent(ProductListUiState(isError = true))

        composeRule.onNodeWithText("ops, algo deu errado").assertIsDisplayed()
        composeRule.onNodeWithText("tentar novamente").assertIsDisplayed()
    }

    @Test
    fun typingInSearchField_invokesOnQueryChange() {
        var lastQuery = ""
        composeRule.setContent {
            EnjoeiTheme {
                ProductListContent(
                    state = ProductListUiState(),
                    onQueryChange = { lastQuery = it },
                    onLoadMore = {},
                    onRetryInitial = {},
                    onRetryNextPage = {}
                )
            }
        }

        composeRule.onNodeWithTag(SearchFieldTestTag).performTextInput("vestido")

        assert(lastQuery == "vestido") { "expected 'vestido' but was '$lastQuery'" }
    }

    private fun setContent(state: ProductListUiState) {
        composeRule.setContent {
            EnjoeiTheme {
                ProductListContent(
                    state = state,
                    onQueryChange = {},
                    onLoadMore = {},
                    onRetryInitial = {},
                    onRetryNextPage = {}
                )
            }
        }
    }
}

private fun androidx.compose.ui.test.SemanticsNodeInteractionCollection.assertCountAtLeastOne() {
    fetchSemanticsNodes().let { nodes ->
        check(nodes.isNotEmpty()) { "expected at least one matching node but found none" }
    }
}
