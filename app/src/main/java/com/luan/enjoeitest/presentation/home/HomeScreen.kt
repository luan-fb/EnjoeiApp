package com.luan.enjoeitest.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luan.enjoeitest.core.ui.components.EnjoeiHeader
import com.luan.enjoeitest.core.ui.theme.EnjoeiBrandPurple
import com.luan.enjoeitest.core.ui.theme.EnjoeiMuted
import com.luan.enjoeitest.core.ui.theme.EnjoeiOnBrand
import com.luan.enjoeitest.core.ui.theme.EnjoeiPriceText
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme
import com.luan.enjoeitest.core.ui.theme.MontserratFontFamily

/**
 * Vitrine do app híbrido.
 *
 * Existe para tornar a comparação possível: a mesma listagem, com o mesmo
 * design e o mesmo comportamento, aberta em duas stacks a partir do mesmo
 * ponto — e, do lado de quem chama, pelo mesmo método.
 */
@Composable
fun HomeScreen(
    onOpenNative: () -> Unit,
    onOpenFlutter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        EnjoeiHeader()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "a mesma tela, duas stacks",
                style = TextStyle(
                    fontFamily = MontserratFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                ),
                color = EnjoeiPriceText,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "as duas são abertas pelo mesmo AppNavigator — " +
                    "quem chama não sabe qual é qual",
                style = TextStyle(
                    fontFamily = MontserratFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                ),
                color = EnjoeiMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )

            DestinationButton(
                label = "abrir em Compose",
                onClick = onOpenNative,
                modifier = Modifier.padding(top = 40.dp),
            )

            DestinationButton(
                label = "abrir em Flutter",
                onClick = onOpenFlutter,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun DestinationButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = EnjoeiBrandPurple,
            contentColor = EnjoeiOnBrand,
        ),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = MontserratFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    EnjoeiTheme {
        HomeScreen(onOpenNative = {}, onOpenFlutter = {})
    }
}
