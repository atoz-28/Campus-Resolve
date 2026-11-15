package com.campusresolve.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = CampusNavy,
    onPrimary = CampusSurface,
    secondary = CampusTeal,
    onSecondary = CampusSurface,
    secondaryContainer = Color(0xFFDCEBE8),
    onSecondaryContainer = CampusNavy,
    tertiary = CampusSuccess,
    background = CampusBackground,
    onBackground = CampusCharcoal,
    surface = CampusSurface,
    onSurface = CampusCharcoal,
    surfaceVariant = Color(0xFFEBF0EF),
    onSurfaceVariant = CampusMuted,
    error = CampusError,
    outline = CampusBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFAFC8DB),
    onPrimary = CampusNavyDark,
    secondary = Color(0xFFA7C9C7),
    onSecondary = CampusNavyDark,
    tertiary = Color(0xFF9BC9A8),
    background = Color(0xFF111A20),
    onBackground = Color(0xFFE4EAEC),
    surface = Color(0xFF18242C),
    onSurface = Color(0xFFE4EAEC),
    surfaceVariant = Color(0xFF26343D),
    onSurfaceVariant = Color(0xFFB7C4C9),
    error = Color(0xFFFFB4AB),
    outline = Color(0xFF465760)
)

@Composable
fun CampusResolveTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
