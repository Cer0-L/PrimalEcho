/*
 * InicioScreen.kt: pantalla principal de la app.
 * Portada del juego, historia, recorrido por niveles y contacto (correo y redes).
 */
package com.example.primalecho.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.primalecho.R
import com.example.primalecho.components.*
import com.example.primalecho.ui.theme.*

/**
 * Pantalla de inicio. Es lo primero que ve el usuario: portada con el logo, la historia
 * de Kael y Kiro, una vista previa del tutorial y los dos niveles, y los datos de contacto.
 * Los botones de la portada llevan a la guía y al catálogo de personajes.
 *
 * @param onNavigateToComoJugar abre la guía de Cómo jugar.
 * @param onNavigateToPersonajes abre la pantalla de Personajes.
 */
@Composable
fun InicioScreen(
    onNavigateToComoJugar: () -> Unit = {},
    onNavigateToPersonajes: () -> Unit = {}
) {
    val context = LocalContext.current

    // Abre una URL en el navegador del teléfono (se ignora si está vacía).
    fun abrirEnlace(url: String) {
        if (url.isNotBlank()) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EchoInk)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 48.dp)
    ) {
        // 1. HERO / PORTADA
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.portada),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x8806121C),
                                Color(0xCC06121C),
                                EchoInk
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 52.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logosjuegomejsf),
                    contentDescription = "Primal Echo",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "EL MUNDO DESPERTÓ",
                    style = MaterialTheme.typography.labelSmall,
                    color = EchoEyebrowCyan,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Explora las ruinas de un mundo recuperado por la naturaleza.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = EchoMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))


                // Botón secundario: Comienza el viaje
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
                        text = "Comienza el viaje",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }

                Text(
                    text = "PC · Código fuente para Unity 6 · En desarrollo",
                    style = MaterialTheme.typography.bodySmall,
                    color = EchoFinePrint,
                    textAlign = TextAlign.Center
                )
            }
        }

        HorizontalDivider(color = EchoLine)

        // HISTORIA
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Las ruinas guardan las respuestas.",
                style = MaterialTheme.typography.headlineLarge,
                color = EchoPaper
            )
            Text(
                text = "Tras el ataque a su comunidad, Kael sigue las pistas hacia unas antiguas instalaciones. Kiro lo acompaña por la selva que las oculta.",
                style = MaterialTheme.typography.bodyLarge,
                color = EchoMuted
            )
            EchoEditorialLink(
                text = "Conoce a los personajes ↗",
                onClick = onNavigateToPersonajes
            )
        }

        HorizontalDivider(color = EchoLine)

        //  EL RECORRIDO
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "El recorrido",
                style = MaterialTheme.typography.headlineLarge,
                color = EchoPaper
            )

            LevelPreviewCard(
                imageRes = R.drawable.imgclaro,
                status = "TUTORIAL",
                title = "Claro del Despertar",
                description = "Árboles, lianas y hongos del Claro del Despertar.",
                onClick = onNavigateToComoJugar
            )
            LevelPreviewCard(
                imageRes = R.drawable.imgnivel1,
                status = "NIVEL 1",
                title = "Valle del Eco",
                description = "Estalactitas, rocas y cristales en la cueva del Valle del Eco.",
                onClick = onNavigateToComoJugar
            )
            LevelPreviewCard(
                imageRes = R.drawable.imgnivel2,
                status = "NIVEL 2",
                title = "Instalaciones abandonadas",
                description = "Pasarelas, tuberías y equipos de las instalaciones abandonadas.",
                onClick = onNavigateToComoJugar
            )
        }

        HorizontalDivider(color = EchoLine)
        Spacer(modifier = Modifier.height(16.dp))

        // CONTACTO: correo del estudio y redes oficiales (Instagram y Facebook)
        EchoPageHero(
            eyebrow = "MONSTERBYTE STUDIOS",
            title = "Seguimos\nconstruyendo este mundo.",
            subtitle = "Comparte una duda, un error o una sugerencia sobre Primal Echo."
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EchoEyebrow("CONTACTO")
            Text(
                text = "Hablemos.",
                style = MaterialTheme.typography.headlineLarge,
                color = EchoPaper
            )
            Text(
                text = "Escríbenos directamente a nuestro correo:",
                style = MaterialTheme.typography.bodyMedium,
                color = EchoMuted
            )
            EchoEditorialLink(
                text = "primalechoutm@gmail.com",
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:primalechoutm@gmail.com")
                        putExtra(Intent.EXTRA_SUBJECT, "Contacto desde App Primal Echo")
                    }
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = EchoLine)
            Spacer(modifier = Modifier.height(8.dp))

            EchoEyebrow(
                "REDES SOCIALES",
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Text(
                text = "Sigue el desarrollo de Primal Echo:",
                style = MaterialTheme.typography.bodyMedium,
                color = EchoMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            SocialLinkRow(
                iconRes = R.drawable.instalog,
                label = "Instagram",
                onClick = { abrirEnlace("https://www.instagram.com/primalechoutm?cnvx=and0ZHFxbzFieXN0") }
            )
            SocialLinkRow(
                iconRes = R.drawable.facelog,
                label = "Facebook",
                onClick = { abrirEnlace("https://www.facebook.com/share/1VeAKT5VEw/") }
            )
        }
    }
}

/**
 * Tarjeta con imagen, estado y descripción de un nivel del juego; al tocarla abre la guía.
 */
@Composable
private fun LevelPreviewCard(
    imageRes: Int,
    status: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(EchoCard)
            .border(1.dp, EchoCardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        )

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = EchoAccent
                )
                Text(
                    text = "↗",
                    color = EchoAccent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = EchoPaper
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = EchoMuted
            )
        }
    }
}
