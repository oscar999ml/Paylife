package com.example.pastelpaylife1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ===== Paleta semántica Paylife (compatibilidad con código existente) =====
// Estos colores mapean al MaterialTheme.colorScheme para consistencia

val CreamBg = Color(0xFFFDFBF7)           // background
val SurfaceWhite = Color(0xFFFFFFFF)       // surface
val SurfaceContainer = Color(0xFFF2EDF7)   // surfaceContainer
val SurfaceContainerHigh = Color(0xFFECE6F6) // surfaceContainerHigh

val Lavender = Color(0xFFEDE9FE)           // primaryContainer
val LavenderDark = Color(0xFF6D28D9)       // primary
val LavenderSoft = Color(0xFFD6C8FF)       // inversePrimary

val Mint = Color(0xFFCCF9FC)               // secondaryContainer
val MintDark = Color(0xFF006874)           // secondary
val MintSoft = Color(0xFF7FD9DD)           // secondary (dark)

val Peach = Color(0xFFFFDDB3)              // tertiaryContainer
val PeachDark = Color(0xFF8C5400)          // tertiary

val Rose = Color(0xFFFFDAD6)               // errorContainer
val RoseDark = Color(0xFFBA1A1A)           // error

val Ink = Color(0xFF1D1B20)                // onBackground / onSurface
val InkSoft = Color(0xFF6B7280)            // onSurfaceVariant ~60%
val InkMedium = Color(0xFF49454F)          // onSurfaceVariant

val BorderSoft = Color(0xFFE6E0EB)         // outlineVariant

// ===== Helpers para usar colores del tema dinámicamente =====
@Composable
fun PaylifeColors(): ColorScheme = MaterialTheme.colorScheme

@Composable
fun paylifeBackground(): Color = MaterialTheme.colorScheme.background

@Composable
fun paylifeSurface(): Color = MaterialTheme.colorScheme.surface

@Composable
fun paylifeSurfaceContainer(): Color = MaterialTheme.colorScheme.surfaceContainer

@Composable
fun paylifeSurfaceContainerHigh(): Color = MaterialTheme.colorScheme.surfaceContainerHigh

@Composable
fun paylifePrimary(): Color = MaterialTheme.colorScheme.primary

@Composable
fun paylifePrimaryContainer(): Color = MaterialTheme.colorScheme.primaryContainer

@Composable
fun paylifeOnPrimaryContainer(): Color = MaterialTheme.colorScheme.onPrimaryContainer

@Composable
fun paylifeSecondary(): Color = MaterialTheme.colorScheme.secondary

@Composable
fun paylifeSecondaryContainer(): Color = MaterialTheme.colorScheme.secondaryContainer

@Composable
fun paylifeOnSecondaryContainer(): Color = MaterialTheme.colorScheme.onSecondaryContainer

@Composable
fun paylifeTertiary(): Color = MaterialTheme.colorScheme.tertiary

@Composable
fun paylifeTertiaryContainer(): Color = MaterialTheme.colorScheme.tertiaryContainer

@Composable
fun paylifeOnTertiaryContainer(): Color = MaterialTheme.colorScheme.onTertiaryContainer

@Composable
fun paylifeError(): Color = MaterialTheme.colorScheme.error

@Composable
fun paylifeErrorContainer(): Color = MaterialTheme.colorScheme.errorContainer

@Composable
fun paylifeOnErrorContainer(): Color = MaterialTheme.colorScheme.onErrorContainer

@Composable
fun paylifeOnSurface(): Color = MaterialTheme.colorScheme.onSurface

@Composable
fun paylifeOnSurfaceVariant(): Color = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun paylifeOutline(): Color = MaterialTheme.colorScheme.outline

@Composable
fun paylifeOutlineVariant(): Color = MaterialTheme.colorScheme.outlineVariant