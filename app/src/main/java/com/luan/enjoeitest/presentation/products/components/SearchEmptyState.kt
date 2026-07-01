package com.luan.enjoeitest.presentation.products.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luan.enjoeitest.R
import com.luan.enjoeitest.core.ui.theme.EnjoeiBrandPurple
import com.luan.enjoeitest.core.ui.theme.EnjoeiOnBrand
import com.luan.enjoeitest.core.ui.theme.EnjoeiPriceText
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme
import com.luan.enjoeitest.core.ui.theme.MontserratFontFamily

@Composable
fun SearchEmptyState(
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        Text(
            text = stringResource(id = R.string.search_empty_title),
            style = TextStyle(
                fontFamily = MontserratFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                lineHeight = 36.sp
            ),
            color = EnjoeiPriceText,
            modifier = Modifier
                .padding(top = 38.dp)
                .padding(horizontal = 20.dp)
        )

        Text(
            text = stringResource(id = R.string.search_empty_message),
            style = TextStyle(
                fontFamily = MontserratFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp
            ),
            color = EnjoeiPriceText,
            modifier = Modifier
                .padding(top = 22.dp)
                .padding(horizontal = 20.dp)
        )

        Button(
            onClick = onClearSearch,
            colors = ButtonDefaults.buttonColors(
                containerColor = EnjoeiBrandPurple,
                contentColor = EnjoeiOnBrand
            ),
            shape = RoundedCornerShape(percent = 50),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .padding(top = 43.dp)
                .padding(start = 20.dp)
                .width(140.dp)
                .height(48.dp)
        ) {
            Text(
                text = stringResource(id = R.string.clear_search),
                style = TextStyle(
                    fontFamily = MontserratFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            )
        }

        Image(
            painter = painterResource(id = R.drawable.ic_empty_search),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .padding(top = 60.dp)
                .fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun SearchEmptyStatePreview() {
    EnjoeiTheme { SearchEmptyState(onClearSearch = {}) }
}