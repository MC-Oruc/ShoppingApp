package com.example.shoppingapp.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

// Tema Modu Enum
enum class ThemeMode {
    SYSTEM,     // Sistem ayarına göre
    LIGHT,      // Her zaman açık
    DARK        // Her zaman karanlık
}

/**
 * Visual density for the "Overview / Genel Durum" summary card.
 *
 * - [COMPACT]: takes less vertical space.
 * - [COMFORTABLE]: roomier, classic layout.
 */
enum class SummaryCardDensity {
    COMPACT,
    COMFORTABLE
}

/**
 * Display mode for the order list.
 *
 * - [CARD]: Full expandable cards with all details (default).
 * - [COMPACT]: Condensed list items showing essential info only.
 * - [GRID]: Two-column grid layout for quick overview.
 */
enum class OrderListViewMode {
    CARD,
    COMPACT,
    GRID
}

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

@Composable
fun ShoppingAppTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // Animasyonlu renk geçişleri
    val animatedColorScheme = colorScheme.copy(
        primary = animateColor(colorScheme.primary),
        onPrimary = animateColor(colorScheme.onPrimary),
        primaryContainer = animateColor(colorScheme.primaryContainer),
        onPrimaryContainer = animateColor(colorScheme.onPrimaryContainer),
        secondary = animateColor(colorScheme.secondary),
        onSecondary = animateColor(colorScheme.onSecondary),
        secondaryContainer = animateColor(colorScheme.secondaryContainer),
        onSecondaryContainer = animateColor(colorScheme.onSecondaryContainer),
        tertiary = animateColor(colorScheme.tertiary),
        onTertiary = animateColor(colorScheme.onTertiary),
        tertiaryContainer = animateColor(colorScheme.tertiaryContainer),
        onTertiaryContainer = animateColor(colorScheme.onTertiaryContainer),
        background = animateColor(colorScheme.background),
        onBackground = animateColor(colorScheme.onBackground),
        surface = animateColor(colorScheme.surface),
        onSurface = animateColor(colorScheme.onSurface),
        surfaceVariant = animateColor(colorScheme.surfaceVariant),
        onSurfaceVariant = animateColor(colorScheme.onSurfaceVariant),
        error = animateColor(colorScheme.error),
        onError = animateColor(colorScheme.onError),
        outline = animateColor(colorScheme.outline),
        outlineVariant = animateColor(colorScheme.outlineVariant)
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme

            // Edge-to-edge handling without deprecated statusBarColor
            WindowCompat.setDecorFitsSystemWindows(window, false)
            view.setBackgroundColor(colorScheme.background.toArgb())
            ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
                val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
                v.setPadding(0, statusBarInsets.top, 0, 0)
                insets
            }
            ViewCompat.requestApplyInsets(view)
        }
    }

    MaterialTheme(
        colorScheme = animatedColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
private fun animateColor(targetColor: Color): Color {
    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 400),
        label = "color_animation"
    )
    return animatedColor
}
