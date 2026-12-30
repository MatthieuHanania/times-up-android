package com.timesup.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TimesUpColorScheme = lightColorScheme(
    primary = Team1Coral,
    onPrimary = Color.White,
    primaryContainer = Team1CoralSoft,
    onPrimaryContainer = Team1CoralDark,
    secondary = Team2Teal,
    onSecondary = Color.White,
    secondaryContainer = Team2TealSoft,
    onSecondaryContainer = Team2TealDark,
    tertiary = SunshineGold,
    onTertiary = DeepInk,
    tertiaryContainer = SunshineGoldSoft,
    onTertiaryContainer = DeepInk,
    background = CreamCanvas,
    onBackground = DeepInk,
    surface = SurfaceWhite,
    onSurface = DeepInk,
    surfaceVariant = SurfaceWarm,
    onSurfaceVariant = MutedInk,
    outline = SoftOutline,
    error = UrgentRose,
    onError = Color.White,
    errorContainer = UrgentRoseSoft,
    onErrorContainer = UrgentRose,
)

@Composable
fun TimesUpTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TimesUpColorScheme,
        typography = TimesUpTypography,
        shapes = TimesUpShapes,
        content = content,
    )
}
