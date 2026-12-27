package com.example.banksampah.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGelap,
    onPrimary = OnPrimaryGelap,
    primaryContainer = PrimaryContainerGelap,
    onPrimaryContainer = OnPrimaryContainerGelap,
    secondary = SecondaryGelap,
    onSecondary = OnSecondaryGelap,
    secondaryContainer = SecondaryContainerGelap,
    onSecondaryContainer = OnSecondaryContainerGelap,
    tertiary = TertiaryGelap,
    onTertiary = Color(0xFF03363F),
    tertiaryContainer = Color(0xFF224C57),
    onTertiaryContainer = Color(0xFFBFE9F8),
    background = LatarGelap,
    onBackground = TeksGelap,
    surface = LatarGelap,
    onSurface = TeksGelap,
    surfaceVariant = SurfaceVariantGelap,
    onSurfaceVariant = OnSurfaceVariantGelap,
    outline = OutlineGelap,
    outlineVariant = SurfaceVariantGelap,
    surfaceContainerLowest = LatarGelap,
    surfaceContainerLow = SurfaceLowGelap,
    surfaceContainer = SurfaceContainerGelap,
    surfaceContainerHigh = SurfaceHighGelap,
    surfaceContainerHighest = SurfaceHighestGelap,
    inverseSurface = TeksGelap,
    inverseOnSurface = LatarGelap,
    inversePrimary = PrimaryTerang
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryTerang,
    onPrimary = OnPrimaryTerang,
    primaryContainer = PrimaryContainerTerang,
    onPrimaryContainer = OnPrimaryContainerTerang,
    secondary = SecondaryTerang,
    onSecondary = OnSecondaryTerang,
    secondaryContainer = SecondaryContainerTerang,
    onSecondaryContainer = OnSecondaryContainerTerang,
    tertiary = TertiaryTerang,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBFE9F8),
    onTertiaryContainer = Color(0xFF001F27),
    background = LatarTerang,
    onBackground = TeksTerang,
    surface = LatarTerang,
    onSurface = TeksTerang,
    surfaceVariant = SurfaceVariantTerang,
    onSurfaceVariant = OnSurfaceVariantTerang,
    outline = OutlineTerang,
    outlineVariant = SurfaceVariantTerang,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = SurfaceLowTerang,
    surfaceContainer = SurfaceContainerTerang,
    surfaceContainerHigh = SurfaceHighTerang,
    surfaceContainerHighest = SurfaceHighestTerang,
    inverseSurface = TeksTerang,
    inverseOnSurface = LatarTerang,
    inversePrimary = PrimaryGelap
)

@Composable
fun BankSampahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}