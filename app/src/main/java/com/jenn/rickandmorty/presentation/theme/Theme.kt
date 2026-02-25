package com.jenn.rickandmorty.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RickGreen = Color(0xFF97CE4C)
val MortyYellow = Color(0xFFE4A116)
val PortalCyan = Color(0xFF44C4A1)
val DeepSpace = Color(0xFF101D2E)
val DarkSurface = Color(0xFF1A2D42)
val CardBackground = Color(0xFF1F3A50)
val AliveGreen = Color(0xFF55CC44)
val DeadRed = Color(0xFFD63D2E)
val UnknownGray = Color(0xFF9E9E9E)

private val DarkColorScheme = darkColorScheme(
    primary = RickGreen,
    onPrimary = DeepSpace,
    secondary = MortyYellow,
    onSecondary = DeepSpace,
    tertiary = PortalCyan,
    background = DeepSpace,
    onBackground = Color.White,
    surface = DarkSurface,
    onSurface = Color.White,
    surfaceVariant = CardBackground,
    onSurfaceVariant = Color(0xFFB0BEC5),
    error = DeadRed,
    onError = Color.White,
)

@Composable
fun RickAndMortyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
