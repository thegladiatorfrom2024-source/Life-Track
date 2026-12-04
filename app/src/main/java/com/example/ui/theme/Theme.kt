package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val GladiatorDarkColorScheme = darkColorScheme(
    primary = GladiatorGold,
    onPrimary = ArenaObsidian,
    primaryContainer = GladiatorGoldDark,
    onPrimaryContainer = GladiatorGoldLight,
    secondary = HydrationCyan,
    onSecondary = ArenaObsidian,
    secondaryContainer = HydrationCyanContainer,
    onSecondaryContainer = Color(0xFF9CECF5),
    tertiary = VitalityEmerald,
    onTertiary = ArenaObsidian,
    tertiaryContainer = VitalityEmeraldContainer,
    onTertiaryContainer = Color(0xFF9CF2BF),
    error = ArenaCrimson,
    onError = Color.White,
    errorContainer = ArenaCrimsonContainer,
    onErrorContainer = Color(0xFFFFB4B2),
    background = ArenaObsidian,
    onBackground = TextOnDark,
    surface = ArenaSurface,
    onSurface = TextOnDark,
    surfaceVariant = ArenaSurfaceHigh,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ArenaObsidian,
    surfaceContainerLow = ArenaSurface,
    surfaceContainer = ArenaSurfaceHigh,
    surfaceContainerHigh = ArenaSurfaceHighest,
    outline = ArenaOutline,
)

private val GladiatorLightColorScheme = lightColorScheme(
    primary = GladiatorBronze,
    onPrimary = Color.White,
    primaryContainer = GladiatorBronzeContainer,
    onPrimaryContainer = Color(0xFF3A2500),
    secondary = Color(0xFF008394),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1F4F9),
    onSecondaryContainer = Color(0xFF00363E),
    tertiary = Color(0xFF19874B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1F7E1),
    onTertiaryContainer = Color(0xFF04391C),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD8),
    onErrorContainer = Color(0xFF410002),
    background = DaylightBg,
    onBackground = TextOnLight,
    surface = DaylightSurface,
    onSurface = TextOnLight,
    surfaceVariant = DaylightSurfaceHigh,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = DaylightBg,
    surfaceContainer = DaylightSurfaceHigh,
    surfaceContainerHigh = Color(0xFFE3E7F1),
    outline = DaylightOutline,
)

@Composable
fun LifeTrackTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> GladiatorDarkColorScheme
        else -> GladiatorLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LifeTrackTypography,
        content = content,
    )
}
