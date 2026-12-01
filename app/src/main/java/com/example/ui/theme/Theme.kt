package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ArcadeColorScheme = darkColorScheme(
    primary = NesMarioRed,
    onPrimary = NesTextWhite,
    secondary = NesGold,
    onSecondary = NesBlack,
    tertiary = NesPipeGreen,
    onTertiary = NesTextWhite,
    background = NesConsoleDark,
    onBackground = NesTextWhite,
    surface = NesConsolePanel,
    onSurface = NesTextWhite,
    surfaceVariant = NesConsoleBezel,
    onSurfaceVariant = NesTextMuted
)

@Composable
fun SuperMarioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArcadeColorScheme,
        typography = Typography,
        content = content
    )
}
