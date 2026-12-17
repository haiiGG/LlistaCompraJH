// Tema de la aplicación: define los esquemas de color claro/oscuro y aplica el MaterialTheme.
package com.example.llistadelacompraJH.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Esquema de color para el modo oscuro (verdes oscuros sobre fondo casi negro).
private val DarkColorScheme = darkColorScheme(
    primary = GreenContainer,
    secondary = GreenPrimary,
    background = Color(0xFF1A211C),
    surface = Color(0xFF222A24)
)

// Esquema de color para el modo claro: paleta verde/crema de la app.
private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenContainer,
    onPrimaryContainer = GreenDark,
    secondary = GreenDark,
    background = CreamBackground,
    onBackground = TextDark,
    surface = SurfaceLight,
    onSurface = TextDark,
    surfaceVariant = GreenContainer,
    onSurfaceVariant = TextDark
)

/**
 * Tema principal de la aplicación.
 * @param darkTheme si se usa el esquema oscuro (por defecto sigue al sistema).
 * @param dynamicColor si se usan los colores dinámicos de Android 12+ (desactivado para mantener la paleta propia).
 * @param content contenido Compose al que se aplica el tema.
 */
@Composable
fun LlistaDeLaCompraJHTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Elegimos el esquema según el modo y la versión de Android.
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Aplicamos colores y tipografía a todo el contenido.
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
