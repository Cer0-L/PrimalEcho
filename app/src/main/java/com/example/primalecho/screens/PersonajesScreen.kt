/*
 * PersonajesScreen.kt: aliados (Kael, Kiro, Orin) y guardianes del juego.
 */
package com.example.primalecho.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.primalecho.R
import com.example.primalecho.components.*
import com.example.primalecho.ui.theme.*

/**
 * Pantalla de Personajes. Muestra en tarjetas a los aliados (Kael, Kiro y Orin) y a los
 * guardianes (Atlas, Aeris, Centinela Rex y NÉMESIS) con su imagen, rol y descripción.
 *
 * @param onNavigateToComoJugar abre la guía desde una tarjeta.
 */
@Composable
fun PersonajesScreen(
    onNavigateToComoJugar: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EchoInk)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 48.dp)
    ) {


        HorizontalDivider(color = EchoLine)
        // HERO EDITORIAL
        EchoPageHero(
            eyebrow = "HABITANTES DE PRIMAL ECHO",
            title = "Personajes",
            subtitle = "Los aliados y guardianes que encontrarás a lo largo del viaje."
        )

        HorizontalDivider(color = EchoLine)


        // ALIADOS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Aliados",
                style = MaterialTheme.typography.headlineLarge,
                color = EchoPaper
            )

            RosterCard(
                name = "Kael",
                description = "Explorador de la antigua civilización. Se abre paso entre las ruinas con una lanza y un arco.",
                imageRes = R.drawable.kael
            )

            RosterCard(
                name = "Kiro",
                description = "Compañero biomecánico de Kael. Se comunica con sonidos, gestos y señales luminosas.",
                imageRes = R.drawable.kiro
            )

            RosterCard(
                name = "Orin",
                description = "Conoce los senderos del Valle del Eco y lleva años reparando lo que otros dan por perdido.",
                imageRes = R.drawable.orin
            )
        }

        HorizontalDivider(color = EchoLine)

        //  GUARDIANES
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Guardianes",
                style = MaterialTheme.typography.headlineLarge,
                color = EchoPaper
            )

            RosterCard(
                name = "Atlas",
                stage = "Valle del Eco · La cueva",
                description = "Su gola es un escudo: de frente no hay forma de herirlo. Rasca el suelo antes de embestir. Úsalo a tu favor.",
                imageRes =R.drawable.atlas
            )

            RosterCard(
                name = "Aeris",
                stage = "Instalaciones · Arena alta",
                description = "Pelea en vertical. Una luz roja marca su picada justo antes de lanzarse.",
                imageRes = R.drawable.aeris
            )

            RosterCard(
                name = "Centinela Rex",
                stage = "Instalaciones · El final del camino",
                description = "Gruñe antes de embestir y remata con la cola. A media vida, entra en furia y reduce sus pausas.",
                imageRes = R.drawable.centinelarexrugido,
                linkText = "Guía de combate",
                onLinkClick = onNavigateToComoJugar
            )

            RosterCard(
                name = "NÉMESIS",
                description = "Nadie sabe qué es. Las respuestas forman parte del viaje.",
                imageRes = R.drawable.nemesis,
                isLocked = true
            )
        }
    }
}

/**
 * Tarjeta de un personaje.
 *
 * @param stage nivel donde aparece (opcional).
 * @param imageRes ilustración del personaje.
 * @param linkText texto del enlace opcional.
 * @param isLocked muestra la tarjeta como bloqueada (sin spoiler).
 */
@Composable
private fun RosterCard(
    name: String,
    description: String,
    stage: String? = null,
    imageRes: Int? = null,
    linkText: String? = null,
    onLinkClick: (() -> Unit)? = null,
    isLocked: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isLocked) EchoSurface.copy(alpha = 0.7f) else EchoCard)
            .border(
                width = 1.dp,
                color = if (isLocked) EchoLine else EchoCardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (imageRes != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(EchoDeep.copy(alpha = 0.6f))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (isLocked) 0.55f else 1f)
                )
            }
        }

        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge,
            color = if (isLocked) EchoMuted else EchoPaper
        )

        if (stage != null) {
            EchoEyebrow(stage)
        }

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = EchoMuted
        )

        if (linkText != null && onLinkClick != null) {
            EchoEditorialLink(
                text = linkText,
                onClick = onLinkClick
            )
        }
    }
}
