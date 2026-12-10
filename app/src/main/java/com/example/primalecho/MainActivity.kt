/*
 * Primal Echo · App Android (MonsterByte Studios)
 * MainActivity.kt: punto de entrada de la aplicación.
 */
package com.example.primalecho

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.primalecho.navigation.AppNavigation
import com.example.primalecho.ui.theme.PrimalEchoTheme

/**
 * Única actividad de la app. Toda la interfaz está hecha con Jetpack Compose:
 * aplica el tema de Primal Echo y monta la navegación con la barra inferior
 * (Inicio, Personajes, Cómo jugar, Novedades y Progreso).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PrimalEchoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    // Controlador que recuerda en qué pantalla está el usuario.
                    val navHostController = rememberNavController()

                    AppNavigation(navController = navHostController)
                }
            }
        }
    }
}
