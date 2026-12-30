package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val KksDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = Color(0xFF1A140A),
    primaryContainer = GoldContainer,
    onPrimaryContainer = ChampagneGoldBright,
    secondary = WarmAmber,
    onSecondary = Color(0xFF1F140A),
    secondaryContainer = CardHighest,
    onSecondaryContainer = IvoryText,
    tertiary = MocktailTeal,
    onTertiary = Color(0xFF06201D),
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = CharcoalSurface,
    onSurface = IvoryText,
    surfaceVariant = CardElevated,
    onSurfaceVariant = MutedSlate,
    outline = BorderSubtle,
    outlineVariant = Color(0xFF232730),
    error = DangerRed,
    onError = Color(0xFF2B0A0C),
    errorContainer = DangerContainer,
    onErrorContainer = Color(0xFFFCA5A5)
)

private val KksShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun KksTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = KksDarkColorScheme,
        typography = AppTypography,
        shapes = KksShapes,
        content = content
    )
}
