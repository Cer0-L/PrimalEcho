/*
 * Color.kt: paleta de colores de Primal Echo.
 * Los valores Echo* vienen de las variables CSS de la PWA (echo.css y mi_progreso.css).
 */
package com.example.primalecho.ui.theme

import androidx.compose.ui.graphics.Color

// Colores base de plantilla (se mantienen por compatibilidad si alguna vista aún los usa)
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Primera paleta de la app (antes de alinearla con la PWA); se conserva por si alguna vista la usa
val PrimalDarkBackground = Color(0xFF0F172A)
val PrimalCardBackground = Color(0xFF1E293B)
val PrimalCyan = Color(0xFF00E5FF)
val PrimalTextWhite = Color(0xFFF8FAFC)
val PrimalTextGray = Color(0xFF94A3B8)

// Paleta principal de Primal Echo (echo.css & mi_progreso.css)
val EchoInk = Color(0xFF06121C)             // --ink (Fondo principal)
val EchoDeep = Color(0xFF030A10)            // --deep (Footer / fondos profundos)
val EchoInputBg = Color(0xFF030E17)         // .echo-dialog input
val EchoSurface = Color(0xFF091D2A)         // .echo-dialog
val EchoCard = Color(0xFF0C1C28)            // .level-card, .creature-card, .dato, .jefe
val EchoSurfaceAlt = Color(0xFF0C202C)      // .controls-panel
val EchoButtonOutlineBg = Color(0xFF0D202C) // .button-outline
val EchoNavActiveBg = Color(0xFF112A37)     // menú activo
val EchoChipActiveBg = Color(0xFF143B44)    // .guide-nav a.is-active

val EchoPaper = Color(0xFFE4ECE9)           // --paper (Texto principal)
val EchoHeroWhite = Color(0xFFEEF7FF)       // Títulos del Hero
val EchoMuted = Color(0xFF9FB3BE)           // --muted (Párrafos y texto secundario)
val EchoFinePrint = Color(0xFFA5B8C2)       // .fine-print, .image-note

val EchoAccent = Color(0xFF73E3DF)          // --accent (Cian brillante principal)
val EchoEyebrowCyan = Color(0xFFA9E6EC)     // Eyebrow del Hero
val EchoButtonBg = Color(0xFFA7DFDC)        // .button background
val EchoAccentHover = Color(0xFFC0EEEB)     // .button:hover
val EchoOnAccent = Color(0xFF09212A)        // Texto oscuro sobre botón cian

// Bordes y líneas
val EchoLine = Color(0x2C73E3DF)            // --line (#73e3df2c)
val EchoLineStrong = Color(0x5573E3DF)      // Diálogos y divisores fuertes
val EchoLineDefeated = Color(0x8873E3DF)    // .jefe.is-vencido (#73e3df88)
val EchoCardBorder = Color(0x3BABCBD3)      // Borde de tarjetas (#abcbd33b)
val EchoOutlineBorder = Color(0xFF78949F)   // .button-outline border

// Estados de formulario (.form-error / .form-ok): borde, fondo y texto de los avisos
val EchoErrorAccent = Color(0xFFFF9B7A)
val EchoErrorBg = Color(0x14FF9B7A)
val EchoErrorText = Color(0xFFFFD4C4)
val EchoOkBg = Color(0x1473E3DF)

// Colores para los botones del mando (sección Cómo Jugar)
val PadGreenA = Color(0xFF8BE768)
val PadRedB = Color(0xFFFF7979)
val PadBlueX = Color(0xFF7BB9FF)
val PadYellowY = Color(0xFFF7DC70)
