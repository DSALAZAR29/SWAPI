package com.dsalazar.holocron.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaOscuro = darkColorScheme(
    primary = AmarilloStarWars,
    onPrimary = Color.Black,
    background = NegroEspacio,
    onBackground = Color.White,
    surface = GrisSuperficie,
    onSurface = Color.White,
    onSurfaceVariant = GrisTexto,
    error = RojoError
)

@Composable
fun HolocronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaOscuro,
        typography = Typography,
        content = content
    )
}