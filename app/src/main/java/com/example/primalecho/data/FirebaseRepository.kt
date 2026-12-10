/*
 * FirebaseRepository.kt: comunicación con Firebase.
 * - Firebase Authentication (Identity Toolkit): registro, inicio de sesión y renovación del token.
 * - Cloud Firestore: lectura del documento jugadores/{uid} y creación del perfil.
 * Se usa la API REST (HTTPS + JSON), la misma que usa el juego de Unity.
 */
package com.example.primalecho.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Sesión del jugador guardada en el teléfono (la misma cuenta que usa en el juego de PC). */
data class Sesion(
    val uid: String,
    val correo: String,
    val nombre: String,
    val refreshToken: String
)

/** Documento jugadores/{uid} de Firestore, tal como lo guarda el juego. */
data class PartidaFirestore(
    val nombre: String,
    val correo: String,
    val nivelActual: String,
    val checkpoint: String,
    val jefesDerrotados: List<String>,
    val llaveBase: Boolean,
    val fragmentos: Int,
    val frutas: Int,
    val nucleos: Int,
    val corazonesMax: Int,
    val mejoras: List<String>,
    val chips: List<String>,
    val piezas: List<String>,
    val actualizado: String
)

/** Error con un mensaje listo para mostrarse en pantalla. */
class FirebaseException(message: String) : Exception(message)

/**
 * Conexión de la app con Firebase Authentication y Cloud Firestore por medio de su API REST
 * (la misma que usa el juego de Unity). Todas las funciones se ejecutan en Dispatchers.IO.
 */
class FirebaseRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("primal_echo_sesion", Context.MODE_PRIVATE)

    private var idToken: String? = null
    private var tokenVence: Long = 0L

    // SESIÓN ==============================================================================

    /** Sesión guardada en el teléfono, o null si el jugador no ha iniciado sesión. */
    fun sesionGuardada(): Sesion? {
        val uid = prefs.getString("uid", null) ?: return null
        val refresh = prefs.getString("refreshToken", null) ?: return null
        return Sesion(
            uid = uid,
            correo = prefs.getString("correo", "") ?: "",
            nombre = prefs.getString("nombre", "") ?: "",
            refreshToken = refresh
        )
    }

    /** Cierra la sesión: borra los datos guardados en el teléfono y olvida el token en memoria. */
    fun cerrarSesion() {
        prefs.edit().clear().apply()
        idToken = null
        tokenVence = 0L
    }

    /** Inicia sesión con correo y contraseña (signInWithPassword). */
    suspend fun iniciarSesion(correo: String, password: String): Sesion = withContext(Dispatchers.IO) {
        val cuerpo = JSONObject()
            .put("email", correo)
            .put("password", password)
            .put("returnSecureToken", true)
        val datos = post(FirebaseConfig.AUTH_URL + "signInWithPassword?key=" + FirebaseConfig.API_KEY, cuerpo)
        guardarSesion(datos, nombre = datos.optString("displayName"))
    }

    /**
     * Crea la cuenta (signUp), le pone el nombre de explorador y crea el documento
     * jugadores/{uid} con nombre, correo y fecha de creación, igual que el juego.
     */
    suspend fun registrar(nombre: String, correo: String, password: String): Sesion = withContext(Dispatchers.IO) {
        val cuerpo = JSONObject()
            .put("email", correo)
            .put("password", password)
            .put("returnSecureToken", true)
        val datos = post(FirebaseConfig.AUTH_URL + "signUp?key=" + FirebaseConfig.API_KEY, cuerpo)
        val sesion = guardarSesion(datos, nombre = nombre)

        // Nombre visible de la cuenta (lo usan la PWA y el juego).
        runCatching {
            post(
                FirebaseConfig.AUTH_URL + "update?key=" + FirebaseConfig.API_KEY,
                JSONObject()
                    .put("idToken", idToken)
                    .put("displayName", nombre)
                    .put("returnSecureToken", false)
            )
        }

        // Perfil en Firestore: solo nombre, correo y creado (sin tocar el progreso).
        val campos = JSONObject()
            .put("nombre", JSONObject().put("stringValue", nombre))
            .put("correo", JSONObject().put("stringValue", correo))
            .put("creado", JSONObject().put("timestampValue", ahoraIso()))
        val url = "${FirebaseConfig.FIRESTORE_URL}/jugadores/${sesion.uid}" +
            "?updateMask.fieldPaths=nombre&updateMask.fieldPaths=correo&updateMask.fieldPaths=creado"
        request("PATCH", url, JSONObject().put("fields", campos), idToken)

        sesion
    }

    // PARTIDA =============================================================================

    /** Lee jugadores/{uid}. Devuelve null si la cuenta todavía no tiene partida guardada. */
    suspend fun leerPartida(sesion: Sesion): PartidaFirestore? = withContext(Dispatchers.IO) {
        val token = obtenerToken(sesion)
        val url = "${FirebaseConfig.FIRESTORE_URL}/jugadores/${sesion.uid}"
        val doc = try {
            request("GET", url, null, token)
        } catch (e: NoEncontrado) {
            return@withContext null
        }
        val f = doc.optJSONObject("fields") ?: return@withContext null
        if (!f.has("nivelActual")) return@withContext null

        PartidaFirestore(
            nombre = f.texto("nombre"),
            correo = f.texto("correo"),
            nivelActual = f.texto("nivelActual"),
            checkpoint = f.texto("checkpoint"),
            jefesDerrotados = f.lista("jefesDerrotados"),
            llaveBase = f.optJSONObject("llaveBase")?.optBoolean("booleanValue") ?: false,
            fragmentos = f.entero("fragmentos"),
            frutas = f.entero("frutas"),
            nucleos = f.entero("nucleos"),
            corazonesMax = f.entero("corazonesMax"),
            mejoras = f.lista("mejoras"),
            chips = f.lista("chips"),
            piezas = f.lista("piezas"),
            actualizado = f.optJSONObject("actualizado")?.optString("timestampValue") ?: ""
        )
    }

    // TOKENS ==============================================================================

    /** Devuelve un idToken válido; si venció, lo renueva con el refreshToken guardado. */
    private fun obtenerToken(sesion: Sesion): String {
        val actual = idToken
        if (actual != null && System.currentTimeMillis() < tokenVence) return actual

        val cuerpo = "grant_type=refresh_token&refresh_token=" + sesion.refreshToken
        val datos = request(
            "POST", FirebaseConfig.TOKEN_URL, null, null,
            rawBody = cuerpo, contentType = "application/x-www-form-urlencoded"
        )
        val nuevo = datos.optString("id_token")
        if (nuevo.isBlank()) throw FirebaseException("Tu sesión expiró. Vuelve a iniciar sesión.")
        idToken = nuevo
        tokenVence = System.currentTimeMillis() + (datos.optString("expires_in").toLongOrNull() ?: 3600L) * 1000L - 60_000L
        datos.optString("refresh_token").takeIf { it.isNotBlank() }?.let {
            prefs.edit().putString("refreshToken", it).apply()
        }
        return nuevo
    }

    /**
     * Guarda la sesión que devuelve Firebase Authentication (al entrar o registrarse).
     * El idToken se queda en memoria; uid, correo, nombre y refreshToken se guardan en
     * las preferencias privadas para no pedir la contraseña al reabrir la app.
     */
    private fun guardarSesion(datos: JSONObject, nombre: String): Sesion {
        val sesion = Sesion(
            uid = datos.optString("localId"),
            correo = datos.optString("email"),
            nombre = nombre,
            refreshToken = datos.optString("refreshToken")
        )
        idToken = datos.optString("idToken")
        // El token dura "expiresIn" segundos; se renueva un minuto antes por seguridad.
        tokenVence = System.currentTimeMillis() +
            (datos.optString("expiresIn").toLongOrNull() ?: 3600L) * 1000L - 60_000L
        prefs.edit()
            .putString("uid", sesion.uid)
            .putString("correo", sesion.correo)
            .putString("nombre", sesion.nombre)
            .putString("refreshToken", sesion.refreshToken)
            .apply()
        return sesion
    }

    // HTTP ================================================================================

    /** Señal interna para la respuesta 404 (por ejemplo, el jugador aún no tiene partida). */
    private class NoEncontrado : IOException()

    /** Atajo para las peticiones POST sin token (inicio de sesión y registro). */
    private fun post(url: String, cuerpo: JSONObject): JSONObject = request("POST", url, cuerpo, null)

    /**
     * Hace una petición HTTPS a Firebase y devuelve la respuesta como JSON.
     * Convierte los fallos de red y los códigos de error en FirebaseException con un
     * mensaje en español que la interfaz puede mostrar tal cual.
     */
    private fun request(
        metodo: String,
        url: String,
        cuerpo: JSONObject?,
        token: String?,
        rawBody: String? = null,
        contentType: String = "application/json; charset=utf-8"
    ): JSONObject {
        val conexion = try {
            (URL(url).openConnection() as HttpURLConnection)
        } catch (e: IOException) {
            throw FirebaseException("No hay conexión. Revisa tu internet.")
        }
        try {
            // HttpURLConnection no acepta PATCH: se envía como POST con la cabecera de reemplazo.
            if (metodo == "PATCH") {
                conexion.requestMethod = "POST"
                conexion.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            } else {
                conexion.requestMethod = metodo
            }
            // Máximo 15 s para conectar y 15 s para leer, para no dejar la pantalla cargando.
            conexion.connectTimeout = 15_000
            conexion.readTimeout = 15_000
            if (token != null) conexion.setRequestProperty("Authorization", "Bearer $token")

            val body = rawBody ?: cuerpo?.toString()
            if (body != null) {
                conexion.doOutput = true
                conexion.setRequestProperty("Content-Type", contentType)
                conexion.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }

            // Los errores llegan en errorStream; se leen para traducir el mensaje de Firebase.
            val codigo = conexion.responseCode
            val texto = (if (codigo in 200..299) conexion.inputStream else conexion.errorStream)
                ?.bufferedReader()?.use { it.readText() } ?: ""

            if (codigo == 404) throw NoEncontrado()
            if (codigo !in 200..299) throw FirebaseException(traducirError(texto, codigo))
            return if (texto.isBlank()) JSONObject() else JSONObject(texto)
        } catch (e: FirebaseException) {
            throw e
        } catch (e: NoEncontrado) {
            throw e
        } catch (e: IOException) {
            throw FirebaseException("No hay conexión. Revisa tu internet.")
        } finally {
            conexion.disconnect()
        }
    }

    /** Traduce los códigos de error de Firebase (EMAIL_EXISTS, WEAK_PASSWORD…) a mensajes en español. */
    private fun traducirError(texto: String, codigo: Int): String {
        val mensaje = runCatching {
            JSONObject(texto).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
        return when {
            mensaje.startsWith("EMAIL_EXISTS") -> "Ese correo ya tiene una cuenta. Inicia sesión."
            mensaje.startsWith("INVALID_LOGIN_CREDENTIALS") ||
                mensaje.startsWith("INVALID_PASSWORD") ||
                mensaje.startsWith("EMAIL_NOT_FOUND") -> "Correo o contraseña incorrectos."
            mensaje.startsWith("INVALID_EMAIL") -> "El correo no es válido."
            mensaje.startsWith("WEAK_PASSWORD") -> "La contraseña debe tener al menos 6 caracteres."
            mensaje.startsWith("TOO_MANY_ATTEMPTS_TRY_LATER") -> "Demasiados intentos. Espera un momento."
            mensaje.startsWith("USER_DISABLED") -> "Esta cuenta está deshabilitada."
            mensaje.startsWith("TOKEN_EXPIRED") ||
                mensaje.startsWith("INVALID_REFRESH_TOKEN") ||
                mensaje.startsWith("USER_NOT_FOUND") -> "Tu sesión expiró. Vuelve a iniciar sesión."
            codigo == 403 -> "No tienes permiso para leer esta partida."
            else -> "No se pudo conectar con el servidor ($codigo)."
        }
    }

    /** Fecha y hora actual en UTC con el formato ISO 8601 que usa Firestore. */
    private fun ahoraIso(): String {
        val formato = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        formato.timeZone = TimeZone.getTimeZone("UTC")
        return formato.format(System.currentTimeMillis())
    }
}

// Lectura de los valores tipados de Firestore ===============================================

// Firestore REST envuelve cada campo con su tipo, por ejemplo {"fragmentos": {"integerValue": "17"}}.

/** Lee un campo de texto (stringValue); devuelve "" si no existe. */
private fun JSONObject.texto(clave: String): String =
    optJSONObject(clave)?.optString("stringValue") ?: ""

/** Lee un campo numérico; Firestore manda los enteros como texto y a veces como doubleValue. */
private fun JSONObject.entero(clave: String): Int {
    val v = optJSONObject(clave) ?: return 0
    return when {
        v.has("integerValue") -> v.optString("integerValue").toIntOrNull() ?: 0
        v.has("doubleValue") -> v.optDouble("doubleValue").toInt()
        else -> 0
    }
}

/** Lee un arreglo de textos (arrayValue), como jefesDerrotados, mejoras, chips o piezas. */
private fun JSONObject.lista(clave: String): List<String> {
    val valores: JSONArray = optJSONObject(clave)
        ?.optJSONObject("arrayValue")
        ?.optJSONArray("values") ?: return emptyList()
    return (0 until valores.length()).mapNotNull { i ->
        valores.optJSONObject(i)?.optString("stringValue")?.takeIf { it.isNotBlank() }
    }
}
