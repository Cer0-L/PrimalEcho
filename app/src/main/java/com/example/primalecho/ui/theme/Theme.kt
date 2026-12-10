/*
 * Theme.kt: tema oscuro de Material 3 con los colores y formas de Primal Echo.
 */
package com.example.primalecho.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/**
 * Esquema de color oscuro: fondo tinta, textos claros y acento cian.
 */
private val PrimalEchoColorScheme = darkColorScheme(
    primary = EchoAccent,
    onPrimary = EchoOnAccent,
    secondary = EchoAccentHover,
    onSecondary = EchoOnAccent,
    background = EchoInk,
    onBackground = EchoPaper,
    surface = EchoSurface,
    onSurface = EchoPaper,
    surfaceVariant = EchoSurfaceAlt,
    onSurfaceVariant = EchoMuted,
    outline = EchoLine,
    outlineVariant = EchoLineStrong
)

/**
 * Bordes redondeados (14 dp, igual que --radius de la PWA).
 */
val PrimalEchoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp), // --radius: 14px
    large = RoundedCornerShape(14.dp)
)

/**
 * Aplica el tema a toda la app y pinta la barra de estado y la de navegación del sistema
 * con los colores del juego.
 */
@Composable
fun PrimalEchoTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = EchoInk.toArgb()
            window.navigationBarColor = EchoDeep.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = PrimalEchoColorScheme,
        typography = PrimalEchoTypography,
        shapes = PrimalEchoShapes,
        content = content
    )
}
