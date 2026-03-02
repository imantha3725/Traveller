package com.imantha.traveller.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TealPrimary   = Color(0xFF0D7377)
val TealBright    = Color(0xFF14BDAC)
val TealLight     = Color(0xFFB2DFDB)
val TealContainer = Color(0xFF134E4A)
val NavyDark      = Color(0xFF0A1628)
val NavySurface   = Color(0xFF1A2940)
val NavyCard      = Color(0xFF243044)
val Amber         = Color(0xFFF59E0B)
val ErrorRed      = Color(0xFFEF4444)
val ErrorRedDark  = Color(0xFFFF6B6B)
val SurfaceLight  = Color(0xFFF0F4F5)
val TextDark      = Color(0xFF1A2940)
val TextMuted     = Color(0xFF64748B)
val OnDarkText    = Color(0xFFF1F5F9)
val OnDarkMuted   = Color(0xFF94A3B8)

private val LightColors = lightColorScheme(
    primary = TealPrimary, onPrimary = Color.White,
    primaryContainer = TealLight, onPrimaryContainer = TealContainer,
    secondary = TealBright, onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F7F6), onSecondaryContainer = TealContainer,
    tertiary = Amber, onTertiary = Color.White,
    background = SurfaceLight, onBackground = TextDark,
    surface = Color.White, onSurface = TextDark,
    surfaceVariant = Color(0xFFE2EAF0), onSurfaceVariant = TextMuted,
    error = ErrorRed, onError = Color.White, outline = Color(0xFFCBD5E1),
)

private val DarkColors = darkColorScheme(
    primary = TealBright, onPrimary = NavyDark,
    primaryContainer = TealContainer, onPrimaryContainer = TealLight,
    secondary = TealBright, onSecondary = NavyDark,
    secondaryContainer = Color(0xFF0F3D3A), onSecondaryContainer = TealLight,
    tertiary = Amber, onTertiary = NavyDark,
    background = NavyDark, onBackground = OnDarkText,
    surface = NavySurface, onSurface = OnDarkText,
    surfaceVariant = NavyCard, onSurfaceVariant = OnDarkMuted,
    error = ErrorRedDark, onError = NavyDark, outline = Color(0xFF475569),
)

@Composable
fun TravellerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = Shapes(
            small = RoundedCornerShape(12), medium = RoundedCornerShape(16), large = RoundedCornerShape(24)
        ),
        content = content
    )
}
