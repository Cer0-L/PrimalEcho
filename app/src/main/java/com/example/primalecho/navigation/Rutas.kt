/*
 * Rutas.kt: catálogo de rutas de navegación con su título e ícono.
 */
package com.example.primalecho.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Rutas de la app. Cada objeto guarda el texto de la ruta usada por el NavHost,
 * el título que se muestra y su ícono. AppNavigation usa las rutas como texto directo;
 * esta clase queda como catálogo de referencia (Contacto ahora vive dentro de Inicio).
 *
 * @property ruta identificador usado en navController.navigate().
 * @property titulo nombre visible del módulo.
 * @property icono ícono de Material para la barra de navegación.
 */
sealed class Rutas(val ruta: String, val titulo: String, val icono: ImageVector) {
    data object Inicio : Rutas("inicio", "Inicio", Icons.Default.Home)
    data object Novedades : Rutas("novedades", "Novedades", Icons.Default.Notifications)
    data object Personajes : Rutas("personajes", "Personajes", Icons.Default.Person)
    data object ComoJugar : Rutas("como_jugar", "Cómo Jugar", Icons.Default.PlayArrow)
    data object Contacto : Rutas("contacto", "Contacto", Icons.Default.Email)
}
