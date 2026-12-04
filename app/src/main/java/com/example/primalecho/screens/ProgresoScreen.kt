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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.primalecho.components.EchoEyebrow
import com.example.primalecho.ui.theme.*
import com.example.primalecho.components.LoginDialog
import com.example.primalecho.components.RegisterDialog

// MODELOS DE ESTADO =======================================================================

sealed interface ProgresoUiState {
    data object Cargando : ProgresoUiState
    data object SinSesion : ProgresoUiState
    data class SinPartida(val correo: String) : ProgresoUiState
    data class Error(val isLoggedIn: Boolean = false) : ProgresoUiState
    data class Partida(val data: PartidaData) : ProgresoUiState
}

data class PartidaData(
    val correo: String,
    val nombreUsuario: String,
    val actualizado: String,
    val nivelEtiqueta: String,
    val nivel: String,
    val checkpoint: String,
    val jefesResumen: String,
    val corazones: String,
    val llave: String,
    val atlasDerrotado: Boolean = false,
    val aerisDerrotado: Boolean = false,
    val centinelaRexDerrotado: Boolean = false,
    val frutas: Int = 0,
    val nucleos: Int = 0,
    val fragmentos: Int = 0,
    val chips: Int = 0,
    val mejoras: List<String> = emptyList(),
    val piezasArco: List<String> = emptyList()

)


// PANTALLA ================================================================================

@Composable
fun ProgresoScreen(
    initialState: ProgresoUiState = ProgresoUiState.SinSesion,
    onLoginSubmit: (email: String, password: String) -> Unit = { _, _ -> },
    onRegisterSubmit: (nombre: String, email: String, password: String) -> Unit = { _, _, _ -> },
    onLogoutClick: () -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    var uiState by remember { mutableStateOf(initialState) }
    var showLogin by remember { mutableStateOf(false) }
    var showRegister by remember { mutableStateOf(false) }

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
                text = "Mi progreso",
                color = EchoHeroWhite,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium
            )
        }

        HorizontalDivider(color = EchoLine)

        // CONTENIDO SEGÚN ESTADO
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            when (val state = uiState) {
                is ProgresoUiState.Cargando -> VistaCargando()
                is ProgresoUiState.SinSesion -> VistaSinSesion(
                    onLoginClick = { showLogin = true },
                    onRegisterClick = { showRegister = true }
                )
                is ProgresoUiState.SinPartida -> VistaSinPartida(
                    correo = state.correo,
                    onLogoutClick = {
                        uiState = ProgresoUiState.SinSesion
                        onLogoutClick()
                    }
                )
                is ProgresoUiState.Error -> VistaError(
                    isLoggedIn = state.isLoggedIn,
                    onRetryClick = onRetryClick,
                    onLogoutClick = {
                        uiState = ProgresoUiState.SinSesion
                        onLogoutClick()
                    }
                )
                is ProgresoUiState.Partida -> VistaPartida(
                    data = state.data,
                    onLogoutClick = {
                        uiState = ProgresoUiState.SinSesion
                        onLogoutClick()
                    }
                )
            }
        }
    }

    // MODALES DE ACCESO
    if (showLogin) {
        LoginDialog(
            onDismiss = { showLogin = false },
            onSwitchToRegister = {
                showLogin = false
                showRegister = true
            },
            onSubmit = { email, password ->
                onLoginSubmit(email, password)
                val nombre = email.substringBefore("@").ifBlank { "Explorador" }
                uiState = ProgresoUiState.Partida(
                    PartidaData(
                        correo = email,
                        nombreUsuario = nombre,
                        actualizado = "14 de abril de 2026, 20:54",
                        nivelEtiqueta = "NIVEL 2",
                        nivel = "Instalaciones abandonadas",
                        checkpoint = "Acceso a las instalaciones",
                        jefesResumen = "2 de 3",
                        corazones = "6",
                        llave = "Obtenida",
                        atlasDerrotado = true,
                        aerisDerrotado = true,
                        centinelaRexDerrotado = false,
                        frutas = 2,
                        nucleos = 1,
                        fragmentos = 4,
                        chips = 2,
                        mejoras = listOf("Vitalidad I", "Lanza I", "Flechas I"),
                        piezasArco = listOf("Empuñadura", "Cuerda")
                    )
                )
                showLogin = false
            }
        )
    }

    if (showRegister) {
        RegisterDialog(
            onDismiss = { showRegister = false },
            onSwitchToLogin = {
                showRegister = false
                showLogin = true
            },
            onSubmit = { nombre, email, password ->
                onRegisterSubmit(nombre, email, password)
                uiState = ProgresoUiState.SinPartida(correo = email)
                showRegister = false
            }
        )
    }
}

// VISTAS DE ESTADO ========================================================================

@Composable
private fun VistaCargando() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CircularProgressIndicator(
            color = EchoAccent,
            strokeWidth = 2.dp,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = "Buscando tu partida…",
            color = EchoMuted,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun VistaSinSesion(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    EstadoCard(
        title = "Inicia sesión para ver tu partida.",
        body = "Usa tu cuenta del juego de PC para consultar la partida guardada."
    ) {
        Button(
            onClick = onLoginClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = EchoAccent,
                contentColor = EchoInk
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Iniciar sesión",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }

        EchoOutlineActionButton(
            text = "Crear cuenta",
            onClick = onRegisterClick
        )
    }
}

@Composable
private fun VistaSinPartida(
    correo: String,
    onLogoutClick: () -> Unit
) {
    EstadoCard(
        eyebrow = "CUENTA LISTA · $correo",
        title = "Todavía no hay partida guardada.",
        body = "Abre el juego en PC, inicia sesión con esta cuenta y enciende tu primera farola. Tu progreso aparecerá aquí."
    ) {
        EchoOutlineActionButton(
            text = "Cerrar sesión",
            onClick = onLogoutClick
        )
    }
}

@Composable
private fun VistaError(
    isLoggedIn: Boolean,
    onRetryClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    EstadoCard(
        eyebrow = "SIN CONEXIÓN",
        title = "No pudimos leer tu partida.",
        body = "Revisa tu conexión e inténtalo de nuevo."
    ) {
        EchoOutlineActionButton(
            text = "Reintentar",
            onClick = onRetryClick
        )
        if (isLoggedIn) {
            EchoOutlineActionButton(
                text = "Cerrar sesión",
                onClick = onLogoutClick
            )
        }
    }
}

@Composable
private fun VistaPartida(
    data: PartidaData,
    onLogoutClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        // Cabecera
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            EchoEyebrow("EXPLORADOR · ${data.correo}")
            Text(
                text = "Hola, ${data.nombreUsuario}.",
                color = EchoPaper,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontFamily = FontFamily.Serif
            )
            Text(
                text = "Última partida guardada: ${data.actualizado}",
                color = EchoMuted,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            EchoOutlineActionButton(
                text = "Cerrar sesión",
                onClick = onLogoutClick
            )
        }

        // Resumen
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ResumenDatoCard(
                eyebrow = data.nivelEtiqueta,
                value = data.nivel,
                detail = "Punto de control: ${data.checkpoint}"
            )
            ResumenDatoCard(
                eyebrow = "GUARDIANES",
                value = data.jefesResumen,
                detail = "Corazones máximos: ${data.corazones}"
            )
            ResumenDatoCard(
                eyebrow = "LLAVE DE ACCESO",
                value = data.llave
            )
        }

        // Guardianes
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SeccionTitulo("Guardianes")
            JefeEstadoRow("Atlas", data.atlasDerrotado)
            JefeEstadoRow("Aeris", data.aerisDerrotado)
            JefeEstadoRow("Centinela Rex", data.centinelaRexDerrotado)
        }

        // Brazalete
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SeccionTitulo("Brazalete")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InventarioCard(data.frutas, "Frutas de la selva", Modifier.weight(1f))
                InventarioCard(data.nucleos, "Núcleos de centinela", Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InventarioCard(data.fragmentos, "Fragmentos de eco", Modifier.weight(1f))
                InventarioCard(data.chips, "Chips de memoria", Modifier.weight(1f))
            }
        }

        // Listas: Mejoras y Piezas del arco
        ListaProgresoSection("Mejoras", data.mejoras, "Sin mejoras registradas.")
        ListaProgresoSection("Piezas del arco", data.piezasArco, "Sin piezas encontradas.")
    }
}

// COMPONENTES AUX ==================================================================

@Composable
private fun EstadoCard(
    eyebrow: String? = null,
    title: String,
    body: String,
    actions: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(EchoCard)
            .border(1.dp, EchoCardBorder, RoundedCornerShape(14.dp))
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (eyebrow != null) EchoEyebrow(eyebrow)
        Text(
            text = title,
            color = EchoPaper,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            fontFamily = FontFamily.Serif
        )
        Text(
            text = body,
            color = EchoMuted,
            fontSize = 14.sp,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = actions
        )
    }
}

@Composable
private fun EchoOutlineActionButton(
    text: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, EchoOutlineBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = EchoButtonOutlineBg,
            contentColor = EchoPaper
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(vertical = 6.dp)
        )
    }
}

@Composable
private fun SeccionTitulo(text: String) {
    Text(
        text = text,
        color = EchoPaper,
        fontSize = 22.sp,
        fontFamily = FontFamily.Serif
    )
}

@Composable
private fun ResumenDatoCard(
    eyebrow: String,
    value: String,
    detail: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(EchoCard)
            .border(1.dp, EchoCardBorder, RoundedCornerShape(12.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        EchoEyebrow(eyebrow)
        Text(
            text = value,
            color = EchoPaper,
            fontSize = 24.sp,
            fontFamily = FontFamily.Serif
        )
        if (detail != null) {
            Text(
                text = detail,
                color = EchoMuted,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun JefeEstadoRow(
    nombre: String,
    derrotado: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(EchoCard)
            .border(
                width = 1.dp,
                color = if (derrotado) EchoAccent.copy(alpha = 0.5f) else EchoCardBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = nombre,
            color = EchoPaper,
            fontSize = 18.sp,
            fontFamily = FontFamily.Serif
        )
        Text(
            text = if (derrotado) "Derrotado" else "Pendiente",
            color = if (derrotado) EchoAccent else EchoMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun InventarioCard(
    cantidad: Int,
    etiqueta: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(EchoCard)
            .border(1.dp, EchoCardBorder, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = cantidad.toString(),
            color = EchoAccent,
            fontSize = 26.sp,
            fontFamily = FontFamily.Serif
        )
        Text(
            text = etiqueta,
            color = EchoMuted,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun ListaProgresoSection(
    titulo: String,
    items: List<String>,
    emptyText: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(EchoCard)
            .border(1.dp, EchoCardBorder, RoundedCornerShape(12.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SeccionTitulo(titulo)
        if (items.isEmpty()) {
            Text(
                text = emptyText,
                color = EchoMuted,
                fontSize = 13.sp
            )
        } else {
            items.forEach { item ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(EchoAccent)
                    )
                    Text(
                        text = item,
                        color = EchoPaper,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}