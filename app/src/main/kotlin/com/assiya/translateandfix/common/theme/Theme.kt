package com.assiya.translateandfix.common.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AssiyaExtendedColors(
    val misspelledHighlight: Color,
    val misspelledUnderline: Color,
    val successText: Color
)

private val LocalExtendedColors = staticCompositionLocalOf {
    AssiyaExtendedColors(
        misspelledHighlight = MisspelledHighlightLight,
        misspelledUnderline = MisspelledUnderlineLight,
        successText = SuccessGreenLight
    )
}

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerBlue,
    onPrimaryContainer = OnPrimaryContainerBlue,
    secondary = SecondaryTeal,
    onSecondary = OnSecondaryWhite,
    secondaryContainer = SecondaryContainerTeal,
    onSecondaryContainer = OnSecondaryContainerTeal,
    tertiary = TertiaryAmber,
    onTertiary = OnTertiaryWhite,
    tertiaryContainer = TertiaryContainerAmber,
    onTertiaryContainer = OnTertiaryContainerAmber,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = ErrorRed,
    onError = OnErrorWhite,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryBlue,
    onPrimary = DarkOnPrimaryBlue,
    primaryContainer = DarkPrimaryContainerBlue,
    onPrimaryContainer = DarkOnPrimaryContainerBlue,
    secondary = DarkSecondaryTeal,
    onSecondary = DarkOnSecondaryTeal,
    secondaryContainer = DarkSecondaryContainerTeal,
    onSecondaryContainer = DarkOnSecondaryContainerTeal,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = DarkErrorRed,
    onError = DarkOnErrorRed,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

object AssiyaTheme {
    val extendedColors: AssiyaExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}

/**
 * Purpose: Root Material 3 theme wrapper for AssiyaTranslateAndFix providing light/dark color schemes and semantic colors.
 * Usage: Wraps the application's root navigation host inside MainActivity.
 * Key UI elements: MaterialTheme with custom AssiyaExtendedColors via CompositionLocalProvider.
 * Used In: MainActivity.
 */
@Composable
fun AssiyaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        AssiyaExtendedColors(
            misspelledHighlight = MisspelledHighlightDark,
            misspelledUnderline = MisspelledUnderlineDark,
            successText = SuccessGreenDark
        )
    } else {
        AssiyaExtendedColors(
            misspelledHighlight = MisspelledHighlightLight,
            misspelledUnderline = MisspelledUnderlineLight,
            successText = SuccessGreenLight
        )
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AssiyaTypography,
            content = content
        )
    }
}
