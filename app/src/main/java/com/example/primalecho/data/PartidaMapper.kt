/*
 * PartidaMapper.kt: traduce los datos crudos de Firestore a textos legibles.
 *
 * El juego de PC guarda identificadores técnicos (nombres de escena, ids de jefes,
 * fechas ISO). Este objeto los convierte en lo que el jugador ve en "Mi progreso":
 * nombre del nivel, conteo de guardianes, fecha local y nombres de objetos.
 */
package com.example.primalecho.data

import com.example.primalecho.screens.PartidaData
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Convierte el documento de Firestore en los textos que muestra la pantalla "Mi progreso". */
object PartidaMapper {

    /** Nombre de escena de Unity → (etiqueta corta, nombre del nivel). */
    private val niveles = mapOf(
        "Nivel_00_Tutorial" to ("TUTORIAL" to "El Claro del Despertar"),
        "Nivel_01_Valle_del_Eco" to ("NIVEL 1" to "Valle del Eco"),
        "Nivel_02_Base_Tecnologica" to ("NIVEL 2" to "Base Tecnológica"),
        "Nivel_02_Templo_Nemesis" to ("NIVEL 2" to "Base Tecnológica") // nombre anterior de la escena
    )

    /** Id de pieza del arco guardado por el juego → nombre que se muestra. */
    private val piezas = mapOf(
        "celula" to "Célula de plasma",
        "lente" to "Lente de enfoque"
    )

    /** Total de guardianes del juego: Atlas, Aeris, Centinela Rex y NÉMESIS. */
    private const val TOTAL_GUARDIANES = 4

    /**
     * Arma los datos de la pantalla a partir del documento jugadores/{uid}.
     * Si el documento no trae nombre o correo, usa los de la sesión iniciada.
     */
    fun aPantalla(p: PartidaFirestore, sesion: Sesion): PartidaData {
        // Si la escena no está en el mapa, se muestra su nombre técnico en formato legible.
        val (etiqueta, nivel) = niveles[p.nivelActual] ?: ("NIVEL" to legible(p.nivelActual))
        // Los ids se normalizan para aceptar "CentinelaRex", "centinela_rex" o "NÉMESIS".
        val jefes = p.jefesDerrotados.map { normalizarId(it) }
        val atlas = "atlas" in jefes
        val aeris = "aeris" in jefes
        val rex = "centinelarex" in jefes
        val nemesis = "nemesis" in jefes
        val vencidos = listOf(atlas, aeris, rex, nemesis).count { it }
        // Nombre a mostrar: el de la partida, el de la cuenta o la parte del correo antes de la @.
        val nombre = p.nombre.ifBlank { sesion.nombre }.ifBlank { sesion.correo.substringBefore("@") }

        return PartidaData(
            correo = p.correo.ifBlank { sesion.correo },
            nombreUsuario = nombre.ifBlank { "Explorador" },
            actualizado = fecha(p.actualizado),
            nivelEtiqueta = etiqueta,
            nivel = nivel,
            checkpoint = legible(p.checkpoint).ifBlank { "Inicio del nivel" },
            jefesResumen = "$vencidos de $TOTAL_GUARDIANES",
            corazones = if (p.corazonesMax > 0) p.corazonesMax.toString() else "—",
            llave = if (p.llaveBase) "Obtenida" else "Pendiente",
            atlasDerrotado = atlas,
            aerisDerrotado = aeris,
            centinelaRexDerrotado = rex,
            nemesisDerrotado = nemesis,
            frutas = p.frutas,
            nucleos = p.nucleos,
            fragmentos = p.fragmentos,
            chips = p.chips.size, // se muestran cuántos chips hay, no cuáles
            mejoras = p.mejoras.map { legible(it) },
            piezasArco = p.piezas.map { piezas[it.lowercase()] ?: legible(it) }
        )
    }

    /** "NÉMESIS" → "nemesis", "Centinela_Rex" → "centinelarex": minúsculas, sin acentos ni separadores. */
    private fun normalizarId(id: String): String =
        Normalizer.normalize(id, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")     // quita acentos
            .lowercase()
            .replace(Regex("[^a-z0-9]"), "")    // quita espacios, guiones y guiones bajos

    /** "vitalidad_1" → "Vitalidad 1", "CheckpointCueva" → "Checkpoint Cueva". */
    private fun legible(id: String): String {
        if (id.isBlank()) return ""
        // Separa por guiones y por cambios de minúscula a mayúscula, y capitaliza cada palabra.
        return id
            .replace('_', ' ')
            .replace('-', ' ')
            .replace(Regex("(?<=[a-záéíóú])(?=[A-ZÁÉÍÓÚ0-9])"), " ")
            .trim()
            .split(Regex("\\s+"))
            .joinToString(" ") { palabra -> palabra.replaceFirstChar { it.uppercase() } }
    }

    /** Fecha ISO de Firestore → "14 de abril de 2026, 20:54" en la hora del teléfono. */
    private fun fecha(iso: String): String {
        if (iso.isBlank()) return "sin fecha"
        val limpia = iso.replace(Regex("\\.\\d+"), "") // quita fracciones de segundo
        // Si la fecha no tiene el formato esperado se muestra tal cual llegó.
        return runCatching {
            val entrada = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val salida = SimpleDateFormat("d 'de' MMMM 'de' yyyy, HH:mm", Locale("es", "MX"))
            salida.format(entrada.parse(limpia)!!)
        }.getOrDefault(iso)
    }
}
