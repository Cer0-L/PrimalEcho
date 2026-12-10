/*
 * NovedadesScreen.kt: cambios de la versión en desarrollo del juego.
 * Por ahora el contenido es fijo (lista releaseNotes).
 */
package com.example.primalecho.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.primalecho.components.EchoEditorialLink
import com.example.primalecho.components.EchoEyebrow
import com.example.primalecho.ui.theme.*

/**
 * Pantalla de Novedades con accesos a la guía, a Personajes y al Inicio.
 */
@Composable
fun NovedadesScreen(
    onNavigateToComoJugar: () -> Unit = {},
    onNavigateToPersonajes: () -> Unit = {},
    onNavigateToInicio: () -> Unit = {}
) {
    // Notas de la versión que se muestran como lista.
    val releaseNotes = listOf(
        "El Claro del Despertar abre el recorrido con un tutorial paso a paso.",
        "El brazalete reúne el inventario y las mejoras de vitalidad, lanza y flechas.",
        "Los guardianes tienen ataques y señales propios."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EchoInk)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 48.dp)
    ) {
        // HERO EDITORIAL
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF102B3A), EchoInk)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 48.dp)
        ) {
            Text(
                text = "Novedades",
                color = EchoHeroWhite,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium
            )
        }

        HorizontalDivider(color = EchoLine)

        // ENTRADA PRINCIPAL
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EchoCard)
                    .border(1.dp, EchoCardBorder, RoundedCornerShape(14.dp))
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                EchoEyebrow("Noviembre de 2026")

                Text(
                    text = "La versión en desarrollo",
                    style = MaterialTheme.typography.headlineLarge,
                    color = EchoPaper
                )

                // Lista release-notes
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    releaseNotes.forEach { note ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(EchoAccent)
                            )
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodyLarge,
                                color = EchoMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Acciones
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onNavigateToComoJugar,
                        border = BorderStroke(1.dp, EchoOutlineBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = EchoButtonOutlineBg,
                            contentColor = EchoPaper
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Consultar la guía",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }

                }
            }
        }
    }
}
