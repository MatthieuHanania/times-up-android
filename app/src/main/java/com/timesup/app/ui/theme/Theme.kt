package com.timesup.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WarmCoral = Color(0xFFFF5A36)
private val CreamSurface = Color(0xFFFFF8F0)
private val DeepInk = Color(0xFF231917)
private val SunsetGold = Color(0xFFFFC857)
private val MintAccent = Color(0xFF2A9D8F)
private val SoftCard = Color(0xFFFFFFFF)

private val TimesUpColorScheme = lightColorScheme(
    primary = WarmCoral,
    onPrimary = Color.White,
    secondary = MintAccent,
    onSecondary = Color.White,
    tertiary = SunsetGold,
    onTertiary = DeepInk,
    background = CreamSurface,
    onBackground = DeepInk,
    surface = SoftCard,
    onSurface = DeepInk,
)

@Composable
fun TimesUpTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TimesUpColorScheme,
        content = content,
    )
}
