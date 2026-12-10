/*
 * ComoJugarScreen.kt: guía del juego de PC.
 * Recorrido, controles (teclado y mando), objetos del brazalete y consejos.
 */
package com.example.primalecho.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.primalecho.components.*
import com.example.primalecho.ui.theme.*
import kotlinx.coroutines.launch
import com.example.primalecho.R

/**
 * Pantalla Cómo jugar. Usa una lista desplazable con una barra de accesos rápidos
 * que lleva a cada sección (El recorrido, Controles, Brazalete y Supervivencia).
 */
@Composable
fun ComoJugarScreen(
    onNavigateToPersonajes: () -> Unit = {}
) {
    // Estado de la lista (para desplazarse a una sección) y pestaña resaltada.
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var activeTab by remember { mutableIntStateOf(0) }

    // Accesos rápidos: texto del botón e índice del elemento de la lista al que lleva.
    val navItems = listOf(
        "El recorrido" to 1,
        "Controles" to 2,
        "Brazalete" to 3,
        "Supervivencia" to 4
    )

    // Controles de Kael durante el juego.
    val movementControls = remember {
        listOf(
            ControlBinding("Moverse", listOf("A", "D", "←", "→"), listOf("Stick" to null, "Cruceta" to null)),
            ControlBinding("Salto y doble salto", listOf("Espacio"), listOf("A" to PadGreenA)),
            ControlBinding("Lanza", listOf("J", "Z", "Clic izq."), listOf("X" to PadBlueX)),
            ControlBinding("Dash", listOf("Shift", "C"), listOf("RB" to null, "RT" to null)),
            ControlBinding("Arco", listOf("K", "X", "Clic der."), listOf("Y" to PadYellowY)),
            ControlBinding("Fijar apuntado", listOf("Ctrl", "Dir."), listOf("LT" to null, "Dir." to null))
        )
    }

    // Controles dentro del menú del brazalete.
    val braceletControls = remember {
        listOf(
            ControlBinding("Abrir / cerrar", listOf("Tab"), listOf("Start" to null)),
            ControlBinding("Cerrar", listOf("Esc"), listOf("B" to PadRedB)),
            ControlBinding("Cambiar pestaña", listOf("Q", "E"), listOf("LB" to null, "RB" to null)),
            ControlBinding("Navegar", listOf("WASD", "Flechas"), listOf("Stick" to null, "Cruceta" to null)),
            ControlBinding("Confirmar / fruta", listOf("Enter"), listOf("A" to PadGreenA))
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EchoInk)
    ) {
        // Barra de navegación rápida
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EchoInk)
                .border(0.5.dp, EchoLine)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            navItems.forEachIndexed { idx, (label, itemIndex) ->
                val isSelected = activeTab == idx
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isSelected) Color(0xFF143B44) else Color.Transparent,
                            shape = RoundedCornerShape(30.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) EchoAccent else EchoLine,
                            shape = RoundedCornerShape(30.dp)
                        )
                        .clickable {
                            activeTab = idx
                            coroutineScope.launch { listState.animateScrollToItem(itemIndex) }
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color(0xFFC0FFFA) else EchoPaper,
                        fontSize = 11.sp
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 48.dp)
        ) {
            // HERO EDITORIAL
            item {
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
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Cómo jugar",
                            color = EchoHeroWhite,
                            fontSize = 36.sp,
                            lineHeight = 40.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Controles y consejos para la versión de PC.",
                            color = EchoMuted,
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
                HorizontalDivider(color = EchoLine)
            }

            //  EL RECORRIDO
            item {
                SectionContainer(
                    eyebrow = "PRIMEROS PASOS",
                    title = "El recorrido",
                    description = "Los enemigos de práctica del tutorial no se mueven ni atacan."
                ) {
                    PathStepCard(
                        eyebrow = "TUTORIAL",
                        title = "Claro del Despertar",
                        desc = "Practica las acciones básicas para abrir el paso."
                    )
                    PathStepCard(
                        eyebrow = "EL VALLE",
                        title = "Valle del Eco",
                        desc = "Activa las farolas, ayuda a Orin y encuentra la llave de la base."
                    )
                    PathStepCard(
                        eyebrow = "LAS INSTALACIONES",
                        title = "Cruza la barrera",
                        desc = "Usa la llave para abrir la barrera."
                    )
                    KiroTipBox("Las farolas señalan los puntos de control.")
                }

                HorizontalDivider(color = EchoLine)
            }

            // CONTROLES
            item {
                SectionContainer(
                    eyebrow = "MOVIMIENTO Y COMBATE",
                    title = "Controles"
                ) {
                    ControlsPanel(movementControls)

                    Spacer(modifier = Modifier.height(20.dp))

                    EchoEyebrow("CONTROLES DEL BRAZALETE")
                    Spacer(modifier = Modifier.height(8.dp))
                    ControlsPanel(braceletControls)

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x5510313B))
                            .border(1.dp, EchoAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = EchoPaper, fontWeight = FontWeight.Bold)) {
                                    append("Un impulso con la lanza. ")
                                }
                                append("En el aire, dirige el golpe hacia abajo para rebotar sobre un objetivo válido. Para el arco, mantén Ctrl o LT y elige la dirección. Kael se detiene mientras tensa y suelta la flecha.")
                            },
                            color = EchoMuted,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
                HorizontalDivider(color = EchoLine)
            }

            // BRAZALETE
            item {
                SectionContainer(
                    eyebrow = "INVENTARIO Y MEJORAS",
                    title = "Brazalete",
                    description = "Los recursos que encuentras en el camino aparecen en el inventario."
                ) {
                    EchoEditorialLink(
                        text = "Ver los controles del brazalete",
                        onClick = {
                            activeTab = 1
                            coroutineScope.launch { listState.animateScrollToItem(2) }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    BraceletItemRow(
                        title = "Fragmentos de eco",
                        desc = "Se gastan en mejoras de vitalidad, lanza y flechas.",
                        iconRes = R.drawable.fragmento
                    )
                    BraceletItemRow(
                        title = "Núcleos de centinela",
                        desc = "Las mejoras de nivel II requieren núcleos además de fragmentos.",
                        iconRes = R.drawable.nucleo
                    )
                    BraceletItemRow(
                        title = "Frutas de la selva",
                        desc = "Guarda hasta tres. Selecciona una y confirma para recuperar un corazón. Si tu vida está llena, no se consume.",
                        iconRes = R.drawable.fruta
                    )
                    BraceletItemRow(
                        title = "Chips de memoria",
                        desc = "Consulta los registros que encuentres en el inventario.",
                        iconRes = R.drawable.chip
                    )
                    BraceletItemRow(
                        title = "Llave de la base",
                        desc = "Encuéntrala en el nivel 1 y llévala hasta la barrera del nivel 2.",
                        iconRes = R.drawable.llave
                    )
                }
                HorizontalDivider(color = EchoLine)
            }

            // SUPERVIVENCIA
            item {
                SectionContainer(
                    eyebrow = "EN COMBATE",
                    title = "Supervivencia"
                ) {
                    PathStepCard(
                        eyebrow = null,
                        title = "Sigue las farolas",
                        desc = "Activan los puntos de control. Al morir vuelves al último activado con la vida llena."
                    )
                    PathStepCard(
                        eyebrow = null,
                        title = "Reconoce las señales",
                        desc = "Usa el destello de Kiro cuando un ataque esté cerca. Consulta las señales de cada guardián en Personajes."
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    PathStepCard(
                        eyebrow = null,
                        title = "Aprende de Rex",
                        desc = "Evita tensar el arco frente a una embestida. Salta los coletazos y aprovecha su recuperación."
                    )
                    KiroTipBox("Una pausa del enemigo puede ser tu oportunidad.")
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Guía de la versión de PC en desarrollo. Esta app acompaña al juego; no es una versión jugable para celular.",
                        color = EchoFinePrint,
                        fontSize = 11.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

/**
 * Fila con el ícono, nombre y uso de un objeto del brazalete.
 */
@Composable
private fun BraceletItemRow(
    title: String,
    desc: String,
    iconRes: Int? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        HorizontalDivider(color = EchoLine)
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(EchoSurface)
                        .border(1.dp, EchoLine, RoundedCornerShape(8.dp))
                        .padding(6.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    color = EchoPaper,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = desc,
                    color = EchoMuted,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}
