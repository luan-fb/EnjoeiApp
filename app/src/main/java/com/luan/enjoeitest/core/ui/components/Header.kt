package com.luan.enjoeitest.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.luan.enjoeitest.R
import com.luan.enjoeitest.core.ui.theme.EnjoeiDivider
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme

@Composable
fun EnjoeiHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo_enjoei),
                contentDescription = null,
                modifier = Modifier.size(width = 30.dp, height = 33.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(EnjoeiDivider)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EnjoeiHeaderPreview() {
    EnjoeiTheme { EnjoeiHeader() }
}
