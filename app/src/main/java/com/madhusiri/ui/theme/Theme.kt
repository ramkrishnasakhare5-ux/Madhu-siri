package com.madhusiri.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary          = Honey500,
    onPrimary        = Color.White,
    primaryContainer = Honey100,
    onPrimaryContainer = Honey900,

    secondary        = Forest500,
    onSecondary      = Color.White,
    secondaryContainer = Forest100,
    onSecondaryContainer = Forest900,

    tertiary         = Sky500,
    onTertiary       = Color.White,

    background       = Cream100,
    onBackground     = WarmGray900,

    surface          = SurfaceLight,
    onSurface        = WarmGray900,
    surfaceVariant   = Cream200,
    onSurfaceVariant = WarmGray600,

    outline          = WarmGray400,
    error            = AlertRed,
    onError          = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary          = Honey400,
    onPrimary        = Honey900,
    primaryContainer = Honey800,
    onPrimaryContainer = Honey100,

    secondary        = Forest400,
    onSecondary      = Forest900,
    secondaryContainer = Forest700,
    onSecondaryContainer = Forest100,

    background       = SurfaceDark,
    onBackground     = Honey50,

    surface          = WarmGray900,
    onSurface        = Honey50,
    surfaceVariant   = WarmGray800,
    onSurfaceVariant = WarmGray400,

    outline          = WarmGray600,
    error            = AlertRed,
)

@Composable
fun MadhuSiriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MadhuTypography,
        content = content
    )
}
