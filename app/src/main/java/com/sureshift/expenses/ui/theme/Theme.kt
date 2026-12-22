package com.sureshift.expenses.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandGreen = Color(0xFF0B6E4F)
val BrandGreenDark = Color(0xFF07513A)
val BrandSand = Color(0xFFF6F3EC)
val Profit = Color(0xFF1B7F3B)
val Loss = Color(0xFFB3261E)
val Pending = Color(0xFFB26A00)

private val Light = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBCEBD5),
    onPrimaryContainer = BrandGreenDark,
    secondary = Color(0xFF4A6358),
    background = BrandSand,
    onBackground = Color(0xFF1A1C1A),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1A),
    surfaceVariant = Color(0xFFE6E4DC),
    onSurfaceVariant = Color(0xFF50534E),
    error = Loss,
)

private val Dark = darkColorScheme(
    primary = Color(0xFF7FD6AF),
    onPrimary = Color(0xFF003824),
    primaryContainer = BrandGreenDark,
    onPrimaryContainer = Color(0xFFBCEBD5),
    secondary = Color(0xFFB1CCBE),
    background = Color(0xFF141715),
    onBackground = Color(0xFFE2E3DF),
    surface = Color(0xFF1C201D),
    onSurface = Color(0xFFE2E3DF),
    surfaceVariant = Color(0xFF3F443F),
    onSurfaceVariant = Color(0xFFBFC5BE),
    error = Color(0xFFFFB4AB),
)

@Composable
fun KharchaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) Dark else Light,
        content = content,
    )
}

/** Green when money came in, red when it went out. */
@Composable
fun amountColor(paise: Long): Color = when {
    paise > 0 -> if (MaterialTheme.colorScheme.background.red < 0.5f) Color(0xFF7FD6AF) else Profit
    paise < 0 -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}
