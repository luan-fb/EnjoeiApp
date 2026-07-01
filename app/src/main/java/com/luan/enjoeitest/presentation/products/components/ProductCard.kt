package com.luan.enjoeitest.presentation.products.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import androidx.compose.ui.res.stringResource
import com.luan.enjoeitest.R
import com.luan.enjoeitest.core.ui.price.toBrlCurrency
import com.luan.enjoeitest.core.ui.theme.EnjoeiBrandPurple
import com.luan.enjoeitest.core.ui.theme.EnjoeiOnBrand
import com.luan.enjoeitest.core.ui.theme.EnjoeiPriceStrikethrough
import com.luan.enjoeitest.core.ui.theme.EnjoeiPriceText
import com.luan.enjoeitest.core.ui.theme.EnjoeiShimmer
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme
import com.luan.enjoeitest.core.ui.theme.MontserratFontFamily
import com.luan.enjoeitest.domain.model.Product

private val priceStyle = TextStyle(
    fontFamily = MontserratFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp
)

@Composable
fun ProductCard(product: Product, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(3.dp))
    ) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .background(EnjoeiShimmer)
        )
        product.discountPercent?.let { percent ->
            DiscountBadge(
                percent = percent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            )
        }
        PriceBadge(
            product = product,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
        )
    }
}

@Composable
private fun DiscountBadge(percent: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(EnjoeiBrandPurple)
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = stringResource(id = R.string.product_discount_format, percent),
            color = EnjoeiOnBrand,
            style = priceStyle
        )
    }
}

@Composable
private fun PriceBadge(product: Product, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(Color.White)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (product.discountPercent != null && product.salePrice != null) {
            Text(
                text = product.salePrice.toBrlCurrency(),
                style = priceStyle,
                color = EnjoeiBrandPurple
            )
            Text(
                text = product.listedPrice.toBrlCurrency(),
                style = priceStyle.copy(textDecoration = TextDecoration.LineThrough),
                color = EnjoeiPriceStrikethrough,
                modifier = Modifier.padding(start = 4.dp)
            )
        } else {
            Text(
                text = product.listedPrice.toBrlCurrency(),
                style = priceStyle,
                color = EnjoeiPriceText
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardWithDiscountPreview() {
    EnjoeiTheme {
        ProductCard(
            product = Product(
                id = 1L,
                title = "vestido off white zebra agatha",
                imageUrl = "",
                listedPrice = 80.0,
                salePrice = 56.0,
                discountPercent = 30
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardNoDiscountPreview() {
    EnjoeiTheme {
        ProductCard(
            product = Product(
                id = 2L,
                title = "bolsa preta couro",
                imageUrl = "",
                listedPrice = 120.0,
                salePrice = null,
                discountPercent = null
            )
        )
    }
}
