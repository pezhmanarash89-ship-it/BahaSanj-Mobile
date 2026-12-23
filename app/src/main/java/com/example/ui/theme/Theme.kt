package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.LocalAppLanguage
import com.example.ui.localization.LocalAppStrings
import com.example.ui.localization.stringsFor

private val PriceTrackDarkColorScheme = darkColorScheme(
    primary = BluePrimary,
    onPrimary = TextPrimary,
    primaryContainer = BlueDeep,
    onPrimaryContainer = TextPrimary,
    secondary = EmeraldPositive,
    onSecondary = NavyDeepest,
    secondaryContainer = EmeraldBadgeBg,
    onSecondaryContainer = EmeraldPositive,
    tertiary = GoldAccent,
    onTertiary = NavyDeepest,
    tertiaryContainer = GoldBadgeBg,
    onTertiaryContainer = GoldAccent,
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = NavyElevated,
    onSurface = TextPrimary,
    surfaceVariant = NavyRowSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NavyDeepest,
    surfaceContainerLow = NavyBackground,
    surfaceContainer = NavyElevated,
    surfaceContainerHigh = NavyCardTop,
    surfaceContainerHighest = NavyRowSurface,
    outline = CardBorder,
    outlineVariant = CardBorderSubtle,
    error = RedNegative,
    onError = TextPrimary,
    errorContainer = RedBadgeBg,
    onErrorContainer = RedNegative
)

private val PriceTrackShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PriceTrackTheme(
    language: AppLanguage = AppLanguage.PERSIAN,
    content: @Composable () -> Unit
) {
    val strings = stringsFor(language)
    CompositionLocalProvider(
        LocalLayoutDirection provides language.layoutDirection,
        LocalAppLanguage provides language,
        LocalAppStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = PriceTrackDarkColorScheme,
            typography = PriceTrackTypography,
            shapes = PriceTrackShapes,
            content = content
        )
    }
}
