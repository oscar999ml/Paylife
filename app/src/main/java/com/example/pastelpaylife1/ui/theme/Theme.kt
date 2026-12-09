package com.example.pastelpaylife1.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Formas unificadas de Paylife: esquinas suaves y consistentes en toda la app.
private val PaylifeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// ===== LIGHT (la app fuerza light, pero definimos dark por completitud) =====
private val LightColorScheme = lightColorScheme(
    // Primary - Violet profesional
    primary = Color(0xFF6D28D9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),

    // Secondary - Teal para montos/éxito
    secondary = Color(0xFF006874),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCF9FC),
    onSecondaryContainer = Color(0xFF002026),

    // Tertiary - Amber para warnings/pendientes
    tertiary = Color(0xFF8C5400),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDDB3),
    onTertiaryContainer = Color(0xFF2E1900),

    // Error
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),

    // Surface / Background - Cream warm
    background = Color(0xFFFDFBF7),
    onBackground = Color(0xFF1D1B20),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1D1B20),

    // Surface variants (tonal elevation)
    surfaceVariant = Color(0xFFE7E2EC),
    onSurfaceVariant = Color(0xFF49454F),
    surfaceContainer = Color(0xFFF2EDF7),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFECE6F6),
    surfaceContainerHighest = Color(0xFFE6E0EB),

    // Outline
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),

    // Inverse
    inverseSurface = Color(0xFF333036),
    inverseOnSurface = Color(0xFFF5F0F9),
    inversePrimary = Color(0xFFD6C8FF),

    // Scrim
    scrim = Color(0xFF000000),

    // Surface tint (para elevation overlays)
    surfaceTint = Color(0xFF6D28D9)
)

// ===== DARK (por si se habilita en futuro) =====
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFD6C8FF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = Color(0xFF7FD9DD),
    onSecondary = Color(0xFF00373C),
    secondaryContainer = Color(0xFF1B4F54),
    onSecondaryContainer = Color(0xFFCCF9FC),
    tertiary = Color(0xFFFFB870),
    onTertiary = Color(0xFF482700),
    tertiaryContainer = Color(0xFF633B00),
    onTertiaryContainer = Color(0xFFFFDDB3),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1D1B20),
    onBackground = Color(0xFFE6E1E9),
    surface = Color(0xFF1D1B20),
    onSurface = Color(0xFFE6E1E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceContainer = Color(0xFF27242C),
    surfaceContainerLow = Color(0xFF19171D),
    surfaceContainerHigh = Color(0xFF333036),
    surfaceContainerHighest = Color(0xFF3E3B44),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    inverseSurface = Color(0xFFE6E1E9),
    inverseOnSurface = Color(0xFF333036),
    inversePrimary = Color(0xFF6D28D9),
    scrim = Color(0xFF000000),
    surfaceTint = Color(0xFFD6C8FF)
)

@Composable
fun PaylifeTheme(
    darkTheme: Boolean = false, // App fuerza light; param por compatibilidad
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PaylifeShapes,
        content = content
    )
}