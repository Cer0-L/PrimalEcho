/*
 * EchoComponents.kt: componentes visuales reutilizables.
 * Siguen el mismo estilo de la PWA de Primal Echo (colores de echo.css) para que
 * la app y el sitio web se vean como parte del mismo producto.
 */
package com.example.primalecho.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.primalecho.R
import com.example.primalecho.ui.theme.*


// COMPONENTES GLOBALES =========================================================================

/**
 * Texto pequeño en mayúsculas y color cian que va encima de un título ("eyebrow").
 *
 * @param text texto a mostrar; se convierte a mayúsculas.
 */
@Composable
fun EchoEyebrow(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        color = EchoAccent,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 2.2.sp,
        modifier = modifier
    )
}

/**
 * Encabezado grande de una pantalla, con fondo degradado.
 *
 * @param eyebrow texto pequeño superior.
 * @param title título principal.
 * @param subtitle descripción corta debajo del título.
 * @param eyebrowLogoRes logo opcional que aparece junto al eyebrow.
 */
@Composable
fun EchoPageHero(
    eyebrow: String,
    title: String,
    subtitle: String,
    eyebrowLogoRes: Int? = null
) {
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
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EchoEyebrow(eyebrow)
                if (eyebrowLogoRes != null) {
                    Image(
                        painter = painterResource(id = eyebrowLogoRes),
                        contentDescription = "Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
            Text(
                text = title,
                color = EchoHeroWhite,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = EchoMuted,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
        }
    }
}
/**
 * Enlace de texto con flecha (↗) y línea inferior.
 *
 * @param onClick acción al tocarlo (navegar, abrir correo, etc.).
 */
@Composable
fun EchoEditorialLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = text,
                color = EchoPaper,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "↗",
                color = EchoAccent,
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(
            modifier = Modifier.width(180.dp),
            color = EchoLineStrong,
            thickness = 1.dp
        )
    }
}

/**
 * Recuadro con un consejo dicho por Kiro, el compañero de Kael.
 *
 * @param tip texto del consejo.
 * @param imageRes imagen de Kiro que acompaña al texto.
 */
@Composable
fun KiroTipBox(
    tip: String,
    modifier: Modifier = Modifier,
    imageRes: Int = R.drawable.kiro
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .border(BorderStroke(1.dp, EchoLine), RoundedCornerShape(4.dp))
            .background(EchoSurface.copy(alpha = 0.6f))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "Kiro",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = "Kiro: \"$tip\"",
            color = Color(0xFF9FBCC6),
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}


// PANEL DE CONTROLES ======================================================================

/**
 * Acción del juego con sus teclas en teclado y sus botones en el mando.
 *
 * @property action nombre de la acción (Moverse, Dash...).
 * @property keyboardKeys teclas que la ejecutan en PC.
 * @property gamepadKeys botones del mando; el color es para los botones A/B/X/Y (null si no tiene).
 */
data class ControlBinding(
    val action: String,
    val keyboardKeys: List<String>,
    val gamepadKeys: List<Pair<String, Color?>>
)

/**
 * Tabla de controles con un selector para alternar entre Teclado y Mando Xbox.
 *
 * @param bindings lista de acciones a mostrar.
 */
@Composable
fun ControlsPanel(bindings: List<ControlBinding>) {
    var isGamepad by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(EchoSurfaceAlt.copy(alpha = 0.65f))
            .border(1.dp, EchoLine)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .background(EchoDeep)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ToggleButtonItem(
                label = "Teclado",
                selected = !isGamepad,
                onClick = { isGamepad = false }
            )
            ToggleButtonItem(
                label = "Mando Xbox",
                selected = isGamepad,
                onClick = { isGamepad = true }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        bindings.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.action,
                    color = EchoPaper,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isGamepad) {
                        item.keyboardKeys.forEach { key -> KbdChip(key) }
                    } else {
                        item.gamepadKeys.forEach { (key, faceColor) -> PadKeyChip(key, faceColor) }
                    }
                }
            }
            if (index < bindings.lastIndex) {
                HorizontalDivider(color = EchoLine, thickness = 1.dp)
            }
        }
    }
}

/**
 * Botón del selector Teclado / Mando; se resalta cuando está activo.
 */
@Composable
private fun ToggleButtonItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(if (selected) Color(0xFF18404B) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = if (selected) EchoAccent else EchoMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Dibuja una tecla del teclado como una pequeña etiqueta.
 */
@Composable
private fun KbdChip(text: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFF162B38), RoundedCornerShape(4.dp))
            .border(1.dp, Color(0x4D7CABB5), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = EchoPaper,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Dibuja un botón del mando: círculo de color para A/B/X/Y y rectángulo para los demás.
 */
@Composable
private fun PadKeyChip(text: String, faceColor: Color?) {
    val isFace = faceColor != null
    val shape = if (isFace) CircleShape else RoundedCornerShape(6.dp)

    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 30.dp, minHeight = 30.dp)
            .background(Color(0xFF162632), shape)
            .border(width = 1.dp, color = faceColor ?: Color(0xFF708797), shape = shape)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = faceColor ?: Color.White,
            fontSize = if (isFace) 13.sp else 11.sp,
            fontWeight = if (isFace) FontWeight.Bold else FontWeight.Medium
        )
    }
}


/**
 * Fila con el ícono y nombre de una red social; al tocarla abre el enlace.
 */
@Composable
fun SocialLinkRow(
    iconRes: Int,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = EchoAccent,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            color = EchoPaper,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
/**
 * Sección de contenido con eyebrow, título, descripción opcional y contenido libre.
 *
 * @param content elementos que se colocan debajo del encabezado.
 */
@Composable
fun SectionContainer(
    eyebrow: String,
    title: String,
    description: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EchoEyebrow(eyebrow)
        Text(
            text = title,
            color = EchoPaper,
            fontSize = 32.sp,
            lineHeight = 36.sp,
            fontFamily = FontFamily.Serif
        )
        if (description != null) {
            Text(text = description, color = EchoMuted, fontSize = 14.sp, lineHeight = 22.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

/**
 * Paso del recorrido del juego (tutorial, nivel 1, nivel 2) con una línea lateral cian.
 */
@Composable
fun PathStepCard(
    eyebrow: String?,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(64.dp)
                .background(EchoAccent.copy(alpha = 0.5f))
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (eyebrow != null) EchoEyebrow(eyebrow)
            Text(text = title, color = EchoPaper, fontSize = 22.sp, fontFamily = FontFamily.Serif)
            Text(text = desc, color = EchoMuted, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}




