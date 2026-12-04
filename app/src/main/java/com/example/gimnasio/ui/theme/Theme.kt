package com.example.gimnasio.ui.theme


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GimnasioColorScheme = darkColorScheme(
    primary = Champagne,
    onPrimary = Carbon,
    // Contenedores: antes no estaban definidos y Material 3 usaba su morado por defecto
    primaryContainer = Color(0xFF3A3226),      // champagne oscuro
    onPrimaryContainer = Color.White,
    secondary = Esmeralda,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E3D38),    // esmeralda oscuro
    onSecondaryContainer = Color.White,
    tertiary = Coral,
    onTertiary = Carbon,
    tertiaryContainer = Color(0xFF4A2B22),     // coral oscuro
    onTertiaryContainer = Color.White,
    background = Carbon,
    onBackground = Color.White,
    surface = Tarjeta,
    onSurface = Color.White,
    surfaceVariant = TarjetaClara,
    onSurfaceVariant = TextoSuave,
    error = Rojo,
    onError = Color.White
)

@Composable
fun GIMNASIOTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GimnasioColorScheme,
        typography = Typography,
        content = content
    )
}
