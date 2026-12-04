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

val PrimalEchoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp), // --radius: 14px
    large = RoundedCornerShape(14.dp)
)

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