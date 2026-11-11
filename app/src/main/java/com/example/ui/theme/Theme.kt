package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ListonicDarkColorScheme = darkColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = ListonicSurfaceVariant,
    onPrimaryContainer = BrandBlueLight,
    secondary = BrandMint,
    onSecondary = Color.White,
    secondaryContainer = ListonicSurfaceVariant,
    onSecondaryContainer = BrandMintLight,
    tertiary = BogoAmber,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF452200),
    onTertiaryContainer = BogoAmberLight,
    background = ListonicBackground,
    onBackground = ListonicTextPrimary,
    surface = ListonicSurface,
    onSurface = ListonicTextPrimary,
    surfaceVariant = ListonicSurfaceVariant,
    onSurfaceVariant = ListonicTextSecondary,
    outline = ListonicBorder,
    error = AlertRed,
    onError = Color.White
)

@Composable
fun SmartListTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ListonicDarkColorScheme,
        typography = Typography,
        content = content
    )
}
