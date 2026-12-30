package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val KisanLightColorScheme = lightColorScheme(
    primary = FieldGreen,
    onPrimary = CrispWhite,
    primaryContainer = MintSurface,
    onPrimaryContainer = ForestGreen,
    secondary = HarvestGold,
    onSecondary = CrispWhite,
    secondaryContainer = HarvestGoldContainer,
    onSecondaryContainer = DeepAmber,
    tertiary = SkyBlue,
    onTertiary = CrispWhite,
    tertiaryContainer = SkyBlueContainer,
    onTertiaryContainer = InkDark,
    background = WarmIvory,
    onBackground = InkDark,
    surface = CrispWhite,
    onSurface = InkDark,
    surfaceVariant = SoftLeafTint,
    onSurfaceVariant = MossMuted,
    outline = SoftBorder,
    error = AlertRed,
    onError = CrispWhite,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertRed
)

private val KisanDarkColorScheme = darkColorScheme(
    primary = DarkGreenPrimary,
    onPrimary = DarkOnGreen,
    primaryContainer = ForestGreen,
    onPrimaryContainer = MintSurface,
    secondary = DarkGoldSecondary,
    onSecondary = DarkOnGreen,
    secondaryContainer = DeepAmber,
    onSecondaryContainer = HarvestGoldContainer,
    tertiary = SkyBlue,
    onTertiary = CrispWhite,
    background = DarkBg,
    onBackground = CrispWhite,
    surface = DarkSurface,
    onSurface = CrispWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MintSurface,
    outline = ForestGreen,
    error = AlertRed,
    onError = CrispWhite
)

val KisanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KisanMitraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Use Kisan Mitra's signature Green + White agricultural brand palette consistently
    val colorScheme = if (darkTheme) KisanDarkColorScheme else KisanLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KisanShapes,
        content = content
    )
}
