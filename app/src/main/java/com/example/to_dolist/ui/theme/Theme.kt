package com.example.to_dolist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary          = PrimaryBlue,
    onPrimary        = SurfaceWhite,
    primaryContainer = PrimaryBlueLight,
    onPrimaryContainer = PrimaryBlue,
    secondary        = AccentAmber,
    onSecondary      = SurfaceWhite,
    secondaryContainer = AccentAmberLight,
    onSecondaryContainer = AccentAmber,
    background       = BackgroundLight,
    onBackground     = TextPrimary,
    surface          = SurfaceWhite,
    onSurface        = TextPrimary,
    surfaceVariant   = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline          = OutlineLight,
    error            = DangerRed,
    onError          = SurfaceWhite,
)

@Composable
fun ToDoListTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = AppTypography,
        content     = content
    )
}