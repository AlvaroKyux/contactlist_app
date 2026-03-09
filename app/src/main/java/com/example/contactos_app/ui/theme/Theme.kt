package com.example.contactos_app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colorimetría principal
val PrimaryBlue = Color(0xFF1565C0)
val PrimaryBlueDark = Color(0xFF003C8F)
val PrimaryBlueLight = Color(0xFF5E92F3)
val AccentTeal = Color(0xFF00BCD4)
val BackgroundLight = Color(0xFFF5F7FA)
val SurfaceWhite = Color(0xFFFFFFFF)
val OnPrimary = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF212121)
val TextSecondary = Color(0xFF757575)
val DividerColor = Color(0xFFBDBDBD)
val AvatarBackground = Color(0xFF1976D2)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryBlueLight,
    secondary = AccentTeal,
    background = BackgroundLight,
    surface = SurfaceWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun ContactosAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
