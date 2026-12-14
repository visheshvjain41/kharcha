package com.kharcha.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val KharchaDarkColorScheme = darkColorScheme(
    primary = KharchaAccent,
    onPrimary = KharchaOnAccent,
    secondary = KharchaAccent,
    onSecondary = KharchaOnAccent,
    background = KharchaBackground,
    onBackground = KharchaTextPrimary,
    surface = KharchaCard,
    onSurface = KharchaTextPrimary,
    surfaceVariant = KharchaCardElevated,
    onSurfaceVariant = KharchaTextSecondary,
    outline = KharchaDivider,
    error = KharchaDanger,
    onError = KharchaTextPrimary
)

@Composable
fun KharchaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KharchaDarkColorScheme,
        typography = KharchaTypography,
        content = content
    )
}
