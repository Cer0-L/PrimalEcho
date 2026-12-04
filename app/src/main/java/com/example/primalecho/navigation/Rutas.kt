package com.example.primalecho.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Rutas(val ruta: String, val titulo: String, val icono: ImageVector) {
    data object Inicio : Rutas("inicio", "Inicio", Icons.Default.Home)
    data object Novedades : Rutas("novedades", "Novedades", Icons.Default.Notifications)
    data object Personajes : Rutas("personajes", "Personajes", Icons.Default.Person)
    data object ComoJugar : Rutas("como_jugar", "Cómo Jugar", Icons.Default.PlayArrow)
    data object Contacto : Rutas("contacto", "Contacto", Icons.Default.Email)
}