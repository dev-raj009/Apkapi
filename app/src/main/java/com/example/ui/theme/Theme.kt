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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val FreeStudyLightColors = lightColorScheme(
    primary = PrimaryCoffee,
    onPrimary = Color.White,
    primaryContainer = SoftTan,
    onPrimaryContainer = PrimaryText,
    secondary = GoldenAccent,
    onSecondary = DeepBrown,
    secondaryContainer = CardCream,
    onSecondaryContainer = PrimaryText,
    tertiary = DarkCoffee,
    onTertiary = Color.White,
    background = WarmCream,
    onBackground = PrimaryText,
    surface = CardCream,
    onSurface = PrimaryText,
    surfaceVariant = SoftTan,
    onSurfaceVariant = SecondaryText,
    outline = DividerCream,
    outlineVariant = DividerCream,
    error = FavoriteRed,
    onError = Color.White
)

private val FreeStudyDarkColors = darkColorScheme(
    primary = GoldenAccent,
    onPrimary = DeepBrown,
    primaryContainer = PrimaryCoffee,
    onPrimaryContainer = DarkTextPrimary,
    secondary = WarmAmber,
    onSecondary = Color.White,
    secondaryContainer = DarkCardElevated,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = PrimaryCoffee,
    onTertiary = DarkTextPrimary,
    background = DarkSurface,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkDivider,
    outlineVariant = DarkDivider,
    error = Color(0xFFF87171),
    onError = DeepBrown
)

val FreeStudyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FreeStudyTheme(
    appearanceMode: String = "light",
    content: @Composable () -> Unit
) {
    val isDark = when (appearanceMode) {
        "dark" -> true
        "system" -> isSystemInDarkTheme()
        else -> false
    }
    val colorScheme = if (isDark) FreeStudyDarkColors else FreeStudyLightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FreeStudyTypography,
        shapes = FreeStudyShapes,
        content = content
    )
}
