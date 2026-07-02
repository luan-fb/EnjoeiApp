package com.luan.enjoeitest.presentation.products.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.luan.enjoeitest.R
import com.luan.enjoeitest.core.ui.theme.EnjoeiBrandPurple
import com.luan.enjoeitest.core.ui.theme.EnjoeiPriceText
import com.luan.enjoeitest.core.ui.theme.EnjoeiSearchBackground
import com.luan.enjoeitest.core.ui.theme.EnjoeiSearchPlaceholder
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme
import com.luan.enjoeitest.core.ui.theme.MontserratFontFamily

const val SearchFieldTestTag = "search_field"

private val inputTextStyle = TextStyle(
    fontFamily = MontserratFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    color = EnjoeiPriceText
)

private val clearTextStyle = TextStyle(
    fontFamily = MontserratFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    color = EnjoeiBrandPurple
)

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SearchInput(
            text = query,
            onTextChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
        )
        if (query.isNotBlank()) {
            Text(
                text = stringResource(id = R.string.clear_search),
                style = clearTextStyle,
                modifier = Modifier.clickable {
                    onQueryChange("")
                }
            )
        }
    }
}

@Composable
private fun SearchInput(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(EnjoeiSearchBackground)
            .padding(horizontal = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = text,
                    onValueChange = onTextChange,
                    singleLine = true,
                    textStyle = LocalTextStyle.current.merge(inputTextStyle),
                    cursorBrush = SolidColor(EnjoeiBrandPurple),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        imeAction = ImeAction.Search
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(SearchFieldTestTag)
                )
                if (text.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.search_placeholder),
                        style = inputTextStyle.copy(color = EnjoeiSearchPlaceholder)
                    )
                }
            }
            Image(
                painter = painterResource(id = R.drawable.ic_search),
                contentDescription = null,
                colorFilter = ColorFilter.tint(EnjoeiPriceText),
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(18.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchBarEmptyPreview() {
    EnjoeiTheme { SearchBar(query = "", onQueryChange = {}) }
}

@Preview(showBackground = true)
@Composable
private fun SearchBarWithTextPreview() {
    EnjoeiTheme { SearchBar(query = "vestido", onQueryChange = {}) }
}
