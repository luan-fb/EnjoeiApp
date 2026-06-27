package com.luan.enjoeitest.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EnjoeiColors = lightColorScheme(
    primary = EnjoeiBrandPurple,
    onPrimary = EnjoeiOnBrand,
    secondary = EnjoeiBrandPurple,
    onSecondary = EnjoeiOnBrand,
    background = EnjoeiBackground,
    onBackground = EnjoeiOnSurface,
    surface = EnjoeiSurface,
    onSurface = EnjoeiOnSurface,
    onSurfaceVariant = EnjoeiMuted
)

@Composable
fun EnjoeiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EnjoeiColors,
        typography = EnjoeiTypography,
        content = content
    )
}