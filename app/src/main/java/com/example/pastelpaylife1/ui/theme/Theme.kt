package com.example.pastelpaylife1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorSoft = Color(0xFFF6F3FA)

private val PastelColorScheme = lightColorScheme(
    primary = LavenderDark,
    onPrimary = SurfaceWhite,
    primaryContainer = Lavender,
    onPrimaryContainer = Ink,
    secondary = MintDark,
    onSecondary = SurfaceWhite,
    secondaryContainer = Mint,
    onSecondaryContainer = Ink,
    tertiary = Peach,
    onTertiary = Ink,
    background = CreamBg,
    onBackground = Ink,
    surface = SurfaceWhite,
    onSurface = Ink,
    surfaceVariant = ColorSoft,
    onSurfaceVariant = InkSoft,
    outline = BorderSoft,
    error = Rose,
    onError = Ink,
)

@Composable
fun PaylifeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PastelColorScheme,
        typography = Typography,
        content = content
    )
}
