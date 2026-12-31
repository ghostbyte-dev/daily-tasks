package com.daniebeler.dailytasks.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Light
private val LightBackground = Color(0xFFF5F5F3)
private val LightText = Color(0xFF1A1A1A)
private val LightLowest = Color(0xFFFBFBFA)
private val LightLow = Color(0xFFEFEFED)
private val LightContainer = Color(0xFFEAEAE8)
private val LightHigh = Color(0xFFE4E4E2)
private val LightHighest = Color(0xFFDDDDDB)
private val LightVariantText = Color(0xFF5C5C5C)
private val LightOutline = Color(0xFF8A8A8A)
private val LightOutlineVariant = Color(0xFFCFCFCD)
private val LightRed = Color(0xFFB3261E)

// Dark
private val DarkBackground = Color(0xFF121212)
private val DarkText = Color(0xFFEDEDED)
private val DarkLowest = Color(0xFF0E0E0E)
private val DarkLow = Color(0xFF171717)
private val DarkContainer = Color(0xFF1C1C1C)
private val DarkHigh = Color(0xFF222222)
private val DarkHighest = Color(0xFF2A2A2A)
private val DarkVariantText = Color(0xFFA3A3A3)
private val DarkOutline = Color(0xFF7A7A7A)
private val DarkOutlineVariant = Color(0xFF333333)
private val DarkRed = Color(0xFFFF5247)

// Pink
private val PinkBackground = Color(0xFFFDF0F4)
private val PinkText = Color(0xFF7D1F42)
private val PinkPrimary = Color(0xFFD93A70)
private val PinkLowest = Color(0xFFFFF7FA)
private val PinkLow = Color(0xFFF8E2EC)
private val PinkContainer = Color(0xFFF4D6E3)
private val PinkHigh = Color(0xFFF0C7D7)
private val PinkHighest = Color(0xFFE9B7CB)
private val PinkVariantText = Color(0xFF804659)
private val PinkOutline = Color(0xFFAB687E)
private val PinkOutlineVariant = Color(0xFFE4BCCB)
private val PinkRed = Color(0xFFC02636)

// Pink dark
private val PinkDarkBackground = Color(0xFF1A1014)
private val PinkDarkText = Color(0xFFFBE4EC)
private val PinkDarkPrimary = Color(0xFFFF8FB3)
private val PinkDarkLowest = Color(0xFF140B0F)
private val PinkDarkLow = Color(0xFF21151A)
private val PinkDarkContainer = Color(0xFF2A1A21)
private val PinkDarkHigh = Color(0xFF352129)
private val PinkDarkHighest = Color(0xFF422A34)
private val PinkDarkVariantText = Color(0xFFD9A9BA)
private val PinkDarkOutline = Color(0xFFA2788A)
private val PinkDarkOutlineVariant = Color(0xFF523540)
private val PinkDarkRed = Color(0xFFFF6B66)

internal val LightColorScheme = lightColorScheme(
    primary = LightText,
    onPrimary = LightBackground,
    primaryContainer = LightHighest,
    onPrimaryContainer = LightText,
    secondary = LightVariantText,
    onSecondary = LightBackground,
    secondaryContainer = LightHighest,
    onSecondaryContainer = LightText,
    tertiary = LightVariantText,
    onTertiary = LightBackground,
    background = LightBackground,
    onBackground = LightText,
    surface = LightBackground,
    onSurface = LightText,
    surfaceVariant = LightHigh,
    onSurfaceVariant = LightVariantText,
    surfaceContainerLowest = LightLowest,
    surfaceContainerLow = LightLow,
    surfaceContainer = LightContainer,
    surfaceContainerHigh = LightHigh,
    surfaceContainerHighest = LightHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightRed,
    onError = LightBackground,
    onErrorContainer = LightText,
    inverseSurface = LightText,
    inverseOnSurface = LightBackground,
    inversePrimary = LightBackground,
)

internal val DarkColorScheme = darkColorScheme(
    primary = DarkText,
    onPrimary = DarkBackground,
    primaryContainer = DarkHighest,
    onPrimaryContainer = DarkText,
    secondary = DarkVariantText,
    onSecondary = DarkBackground,
    secondaryContainer = DarkHighest,
    onSecondaryContainer = DarkText,
    tertiary = DarkVariantText,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkBackground,
    onSurface = DarkText,
    surfaceVariant = DarkHigh,
    onSurfaceVariant = DarkVariantText,
    surfaceContainerLowest = DarkLowest,
    surfaceContainerLow = DarkLow,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkHigh,
    surfaceContainerHighest = DarkHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkRed,
    onError = DarkBackground,
    onErrorContainer = DarkText,
    inverseSurface = DarkText,
    inverseOnSurface = DarkBackground,
    inversePrimary = DarkBackground,
)

internal val PinkColorScheme = lightColorScheme(
    primary = PinkPrimary,
    onPrimary = PinkBackground,
    primaryContainer = PinkHighest,
    onPrimaryContainer = PinkText,
    secondary = PinkVariantText,
    onSecondary = PinkBackground,
    secondaryContainer = PinkHighest,
    onSecondaryContainer = PinkText,
    tertiary = PinkVariantText,
    onTertiary = PinkBackground,
    background = PinkBackground,
    onBackground = PinkText,
    surface = PinkBackground,
    onSurface = PinkText,
    surfaceVariant = PinkHigh,
    onSurfaceVariant = PinkVariantText,
    surfaceContainerLowest = PinkLowest,
    surfaceContainerLow = PinkLow,
    surfaceContainer = PinkContainer,
    surfaceContainerHigh = PinkHigh,
    surfaceContainerHighest = PinkHighest,
    outline = PinkOutline,
    outlineVariant = PinkOutlineVariant,
    error = PinkRed,
    onError = PinkBackground,
    onErrorContainer = PinkText,
    inverseSurface = PinkText,
    inverseOnSurface = PinkBackground,
    inversePrimary = PinkPrimary,
)

internal val PinkDarkColorScheme = darkColorScheme(
    primary = PinkDarkPrimary,
    onPrimary = PinkDarkBackground,
    primaryContainer = PinkDarkHighest,
    onPrimaryContainer = PinkDarkText,
    secondary = PinkDarkVariantText,
    onSecondary = PinkDarkBackground,
    secondaryContainer = PinkDarkHighest,
    onSecondaryContainer = PinkDarkText,
    tertiary = PinkDarkVariantText,
    onTertiary = PinkDarkBackground,
    background = PinkDarkBackground,
    onBackground = PinkDarkText,
    surface = PinkDarkBackground,
    onSurface = PinkDarkText,
    surfaceVariant = PinkDarkHigh,
    onSurfaceVariant = PinkDarkVariantText,
    surfaceContainerLowest = PinkDarkLowest,
    surfaceContainerLow = PinkDarkLow,
    surfaceContainer = PinkDarkContainer,
    surfaceContainerHigh = PinkDarkHigh,
    surfaceContainerHighest = PinkDarkHighest,
    outline = PinkDarkOutline,
    outlineVariant = PinkDarkOutlineVariant,
    error = PinkDarkRed,
    onError = PinkDarkBackground,
    onErrorContainer = PinkDarkText,
    inverseSurface = PinkDarkText,
    inverseOnSurface = PinkDarkBackground,
    inversePrimary = PinkDarkPrimary,
)

/** Green for everything that is done. Text and icons on top of it use the background color. */
val ColorScheme.success: Color
    get() = if (background.luminance() < 0.5f) Color(0xFF81C784) else Color(0xFF2E7D32)

/** Orange for tasks of earlier days that are still open. Readable as text on the surface colors. */
val ColorScheme.warning: Color
    get() = if (background.luminance() < 0.5f) Color(0xFFFFB74D) else Color(0xFFA84300)

/** Stronger than [warning], for the main text next to it. */
val ColorScheme.warningText: Color
    get() = if (background.luminance() < 0.5f) Color(0xFFFFE0B2) else Color(0xFF5C2600)

/** Background behind [warning] and [warningText]. */
val ColorScheme.warningContainer: Color
    get() = if (background.luminance() < 0.5f) Color(0xFF2A1D10) else Color(0xFFFFEDE3)
