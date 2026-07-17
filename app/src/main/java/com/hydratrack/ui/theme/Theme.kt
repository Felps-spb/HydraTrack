package com.hydratrack.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = HydraPrimary,
    onPrimary = HydraOnPrimary,
    primaryContainer = HydraPrimaryContainer,
    onPrimaryContainer = HydraOnPrimaryContainer,
    secondary = HydraSecondary,
    onSecondary = HydraOnSecondary,
    secondaryContainer = HydraSecondaryContainer,
    onSecondaryContainer = HydraOnSecondaryContainer,
    tertiary = HydraTertiary,
    onTertiary = HydraOnTertiary,
    tertiaryContainer = HydraTertiaryContainer,
    onTertiaryContainer = HydraOnTertiaryContainer,
    background = HydraBackground,
    onBackground = HydraOnBackground,
    surface = HydraSurface,
    onSurface = HydraOnSurface,
    surfaceVariant = HydraSurfaceVariant,
    onSurfaceVariant = HydraOnSurfaceVariant,
    outline = HydraOutline,
    outlineVariant = HydraOutlineVariant,
    error = HydraError,
    onError = HydraOnError,
    errorContainer = HydraErrorContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = HydraDarkPrimary,
    onPrimary = HydraDarkOnPrimary,
    primaryContainer = HydraPrimary,
    onPrimaryContainer = HydraPrimaryContainer,
    secondary = HydraDarkSecondary,
    onSecondary = HydraDarkOnSecondary,
    secondaryContainer = HydraSecondary,
    onSecondaryContainer = HydraSecondaryContainer,
    tertiary = HydraDarkTertiary,
    onTertiary = HydraDarkOnTertiary,
    tertiaryContainer = HydraTertiary,
    onTertiaryContainer = HydraTertiaryContainer,
    background = HydraDarkBackground,
    onBackground = HydraDarkOnBackground,
    surface = HydraDarkSurface,
    onSurface = HydraDarkOnSurface,
    surfaceVariant = HydraDarkSurfaceVariant,
    onSurfaceVariant = HydraDarkOnSurfaceVariant,
    outline = HydraDarkOutline,
    outlineVariant = HydraDarkSurfaceVariant,
    error = HydraDarkError,
    onError = HydraDarkOnError,
    errorContainer = HydraErrorContainer,
)

@Composable
fun HydraTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            if (darkTheme) {
                androidx.compose.material3.dynamicDarkColorScheme(context)
            } else {
                androidx.compose.material3.dynamicLightColorScheme(context)
            }
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
