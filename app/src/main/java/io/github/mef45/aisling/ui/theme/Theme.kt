package io.github.mef45.aisling.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = with(TokyoNight) {
    darkColorScheme(
        primary = Blue,
        onPrimary = BgDark,
        primaryContainer = Blue7,
        onPrimaryContainer = Fg,
        inversePrimary = Blue7,

        secondary = Magenta,
        onSecondary = BgDark,
        secondaryContainer = MagentaDim,
        onSecondaryContainer = Magenta,

        tertiary = Green,
        onTertiary = BgDark,
        tertiaryContainer = GreenDim,
        onTertiaryContainer = Green,

        error = Red,
        onError = BgDark,
        errorContainer = RedDim,
        onErrorContainer = Red,

        background = Bg,
        onBackground = Fg,
        surface = Bg,
        onSurface = Fg,
        surfaceVariant = BgHighlight,
        onSurfaceVariant = FgDark,
        surfaceTint = Blue,

        surfaceDim = Bg,
        surfaceBright = BgBright,
        surfaceContainerLowest = BgDark,
        surfaceContainerLow = BgStormDark,
        surfaceContainer = BgStorm,
        surfaceContainerHigh = BgHighlight,
        surfaceContainerHighest = BgBright,

        inverseSurface = Fg,
        inverseOnSurface = Bg,

        outline = Dark5,
        outlineVariant = FgGutter,
    )
}

@Composable
fun AislingTheme(content: @Composable () -> Unit) {
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}