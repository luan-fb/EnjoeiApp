package com.luan.enjoeitest.core.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.luan.enjoeitest.core.ui.theme.EnjoeiShimmer
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme

fun Modifier.shimmer(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer-progress"
    )
    val highlightColors = listOf(
        Color.Transparent,
        Color.White.copy(alpha = 0.55f),
        Color.Transparent
    )
    drawWithContent {
        drawContent()
        val bandWidth = size.width * 0.6f
        val startX = -bandWidth + progress * (size.width + bandWidth)
        drawRect(
            brush = Brush.linearGradient(
                colors = highlightColors,
                start = Offset(startX, 0f),
                end = Offset(startX + bandWidth, size.height)
            ),
            size = size
        )
    }
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(EnjoeiShimmer)
            .shimmer()
    )
}

@Preview(showBackground = true)
@Composable
private fun ShimmerBoxPreview() {
    EnjoeiTheme {
        ShimmerBox(
            modifier = Modifier
                .size(163.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}
