/*
 * FirebaseConfig.kt: claves y direcciones del proyecto de Firebase.
 */
package com.example.primalecho.data

/**
 * Datos del proyecto de Firebase "primal-echo-auth".
 * Son los mismos que usan el juego de Unity (Assets/Resources/Firebase/firebase_config.json)
 * y la PWA, así las tres plataformas comparten cuentas y partidas.
 */
object FirebaseConfig {
    const val API_KEY = "AIzaSyCI865l-au4OAfv1VZL8zTyPYJA5Z_V-uU"
    const val PROJECT_ID = "primal-echo-auth"

    // Firebase Authentication (Identity Toolkit) y renovación de tokens.
    const val AUTH_URL = "https://identitytoolkit.googleapis.com/v1/accounts:"
    const val TOKEN_URL = "https://securetoken.googleapis.com/v1/token?key=$API_KEY"

    // Cloud Firestore: base de los documentos del proyecto.
    const val FIRESTORE_URL =
        "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents"
}
