package com.scripturepath.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.scripturepath.app.data.prefs.ThemeMode

private val ParchmentLightColors = lightColorScheme(
    primary = Color(0xFF6B4226),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF3DEC8),
    onPrimaryContainer = Color(0xFF2B1608),
    secondary = Color(0xFFB5653A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE0CE),
    onSecondaryContainer = Color(0xFF3A1806),
    tertiary = Color(0xFF4A6B53),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFDF8F2),
    onBackground = Color(0xFF241C16),
    surface = Color(0xFFFDF8F2),
    onSurface = Color(0xFF241C16),
    surfaceVariant = Color(0xFFF2E8DC),
    onSurfaceVariant = Color(0xFF5A4C41),
    outline = Color(0xFFCBBBA9)
)

private val MidnightDarkColors = darkColorScheme(
    primary = Color(0xFFE0B892),
    onPrimary = Color(0xFF3B210E),
    primaryContainer = Color(0xFF553219),
    onPrimaryContainer = Color(0xFFF7E2CE),
    secondary = Color(0xFFE8A47C),
    onSecondary = Color(0xFF441D07),
    secondaryContainer = Color(0xFF633217),
    onSecondaryContainer = Color(0xFFFFDCC7),
    tertiary = Color(0xFF9AC3A5),
    onTertiary = Color(0xFF14351E),
    background = Color(0xFF14110F),
    onBackground = Color(0xFFEDE4DA),
    surface = Color(0xFF1B1714),
    onSurface = Color(0xFFEDE4DA),
    surfaceVariant = Color(0xFF2A231E),
    onSurfaceVariant = Color(0xFFCBBFB2),
    outline = Color(0xFF52463D)
)

@Composable
fun ScripturePathTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) MidnightDarkColors else ParchmentLightColors,
        typography = scriptureTypography(fontScale),
        content = content
    )
}
