/*
 * AppNavigation.kt: estructura general de la app.
 * Contiene la barra superior (logo y título del módulo), la barra de navegación
 * inferior y el NavHost que decide qué pantalla se muestra en cada ruta.
 */
package com.example.primalecho.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.primalecho.R
import com.example.primalecho.screens.*
import com.example.primalecho.ui.theme.*

/**
 * Elemento de la barra inferior: ruta de destino, texto e ícono.
 */
private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Arma el Scaffold principal de la app.
 *
 * @param navController controlador de navegación creado en [com.example.primalecho.MainActivity].
 */
@Composable
fun AppNavigation(navController: NavHostController) {
    val items = listOf(
        BottomNavItem("inicio", "Inicio", Icons.Default.Home),
        BottomNavItem("personajes", "Personajes", Icons.Default.Face),
        BottomNavItem("como_jugar", "Jugar", Icons.Default.PlayArrow),
        BottomNavItem("novedades", "Novedades", Icons.Default.Info),
        BottomNavItem("progresos", "Progreso", Icons.Default.Star)
    )

    // Ruta actual: sirve para resaltar la pestaña activa y cambiar el título.
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Título e imagen según el módulo
    val (tituloModulo, imagenModulo) = when (currentRoute) {
        "inicio" -> "Inicio" to R.drawable.monstersinlog
        "personajes" -> "Personajes" to R.drawable.logoempresa
        "como_jugar" -> "Cómo Jugar" to R.drawable.logoempresa
        "novedades" -> "Novedades" to R.drawable.logoempresa
        "progresos" -> "Progreso" to R.drawable.logoempresa
        else -> "inicio" to R.drawable.logoempresa
    }

    // Cambia de pantalla sin apilar copias: vuelve al inicio del grafo, guarda el estado
    // de la pantalla anterior y lo restaura si el usuario regresa a ella.
    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = EchoInk,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EchoDeep)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = imagenModulo),
                        contentDescription = tituloModulo,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = tituloModulo,
                        color = EchoPaper,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium
                    )
                }
                HorizontalDivider(color = EchoLine)
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = EchoDeep,
                contentColor = EchoPaper
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateTo(item.route) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EchoAccent,
                            selectedTextColor = EchoAccent,
                            indicatorColor = EchoSurface,
                            unselectedIconColor = EchoMuted,
                            unselectedTextColor = EchoMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        // Pantallas registradas. Cada composable() asocia una ruta con su pantalla.
        NavHost(
            navController = navController,
            startDestination = "inicio",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("inicio") {
                InicioScreen(
                    onNavigateToComoJugar = { navigateTo("como_jugar") },
                    onNavigateToPersonajes = { navigateTo("personajes") }
                )
            }
            composable("como_jugar") {
                ComoJugarScreen()
            }
            composable("personajes") {
                PersonajesScreen(
                    onNavigateToComoJugar = { navigateTo("como_jugar") }
                )
            }
            composable("novedades") {
                NovedadesScreen(
                    onNavigateToComoJugar = { navigateTo("como_jugar") },
                    onNavigateToPersonajes = { navigateTo("personajes") },
                    onNavigateToInicio = { navigateTo("inicio") }
                )
            }
            composable("progresos") {
                ProgresoScreen()
            }
        }
    }
}
