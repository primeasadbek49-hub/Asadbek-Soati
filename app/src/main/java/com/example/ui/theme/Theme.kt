package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.view.WindowCompat

private val HorologyDarkScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = OnAmberGold,
    primaryContainer = AmberGoldContainer,
    onPrimaryContainer = AmberGoldBright,
    secondary = PrecisionTeal,
    onSecondary = OnPrecisionTeal,
    secondaryContainer = PrecisionTealContainer,
    onSecondaryContainer = PrecisionTeal,
    tertiary = CategoryHolidayDark,
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = SilverText,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceVariant,
    outline = ObsidianBorder,
    outlineVariant = ObsidianSurfaceVariant,
    error = CoralAlert,
    errorContainer = CoralAlertContainer,
    onErrorContainer = CoralAlert,
)

private val OnBronzeContainer = androidx.compose.ui.graphics.Color(0xFF3E2200)

private val HorologyLightScheme = lightColorScheme(
    primary = BronzeAmber,
    onPrimary = OnBronzeAmber,
    primaryContainer = BronzeAmberContainer,
    onPrimaryContainer = OnBronzeContainer,
    secondary = DeepTeal,
    onSecondary = OnDeepTeal,
    secondaryContainer = DeepTealContainer,
    onSecondaryContainer = DeepTeal,
    tertiary = CategoryHolidayLight,
    background = PorcelainBg,
    onBackground = CharcoalInk,
    surface = PorcelainSurface,
    onSurface = CharcoalInk,
    surfaceVariant = PorcelainSurfaceVariant,
    onSurfaceVariant = GraphiteMuted,
    surfaceContainerLowest = PorcelainSurface,
    surfaceContainerLow = PorcelainSurfaceHigh,
    surfaceContainer = PorcelainSurfaceHigh,
    surfaceContainerHigh = PorcelainSurfaceVariant,
    outline = PorcelainBorder,
    outlineVariant = PorcelainSurfaceVariant,
    error = DeepCoral,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) HorologyDarkScheme else HorologyLightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
