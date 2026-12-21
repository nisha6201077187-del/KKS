package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkHighwayScheme = darkColorScheme(
    primary = HighwaySaffron,
    onPrimary = Color(0xFF1F1100),
    primaryContainer = HighwaySaffronContainer,
    onPrimaryContainer = Color(0xFFFFDCB3),
    secondary = PeacockTeal,
    onSecondary = Color(0xFF00211F),
    secondaryContainer = PeacockTealContainer,
    onSecondaryContainer = Color(0xFF9DF0E6),
    tertiary = BrassGold,
    onTertiary = Color(0xFF231A00),
    background = AsphaltVoid,
    onBackground = ChalkWhite,
    surface = AsphaltSurface,
    onSurface = ChalkWhite,
    surfaceVariant = AsphaltCard,
    onSurfaceVariant = MistGray,
    outline = AsphaltBorder,
    error = SindoorRed,
    onError = Color.White
)

private val LightHighwayScheme = lightColorScheme(
    primary = HighwaySaffronDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5C7),
    onPrimaryContainer = Color(0xFF3A1E00),
    secondary = PeacockTealDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCF2EE),
    onSecondaryContainer = Color(0xFF002A28),
    tertiary = BrassGold,
    onTertiary = Color(0xFF231A00),
    background = DaylightSurface,
    onBackground = DaylightInk,
    surface = DaylightCard,
    onSurface = DaylightInk,
    surfaceVariant = Color(0xFFEDE6DC),
    onSurfaceVariant = DaylightMuted,
    outline = Color(0xFFD1C6B8),
    error = SindoorRed,
    onError = Color.White
)

val HighwayShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BharatYatraTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkHighwayScheme else LightHighwayScheme,
        typography = Typography,
        shapes = HighwayShapes,
        content = content
    )
}
