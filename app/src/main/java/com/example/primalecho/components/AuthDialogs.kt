/*
 * AuthDialogs.kt: ventanas de inicio de sesión y registro.
 * Solo validan los datos que escribe el usuario; la llamada a Firebase la hace
 * ProgresoScreen por medio de FirebaseRepository.
 */
package com.example.primalecho.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.primalecho.ui.theme.*

/**
 * Ventana para iniciar sesión con correo y contraseña.
 * Revisa que el correo tenga @ y que la contraseña no esté vacía antes de enviar.
 *
 * @param onDismiss cierra la ventana.
 * @param onSwitchToRegister cambia a la ventana de registro.
 * @param onSubmit recibe el correo y la contraseña ya validados.
 * @param isLoading muestra el indicador de carga y bloquea los campos.
 * @param errorMessage error que regresó Firebase (tiene prioridad sobre los errores locales).
 */
@Composable
fun LoginDialog(
    onDismiss: () -> Unit,
    onSwitchToRegister: () -> Unit,
    onSubmit: (email: String, password: String) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val activeError = errorMessage ?: localError

    EchoAuthDialogContainer(
        eyebrow = "CUENTA DE PRIMAL ECHO",
        title = "Iniciar sesión",
        subtitle = "Usa la misma cuenta que utilizas en el juego de PC.",
        onDismiss = onDismiss
    ) {
        if (activeError != null) {
            EchoFormBanner(text = activeError, isError = true)
        }

        EchoAuthField(
            label = "Correo electrónico",
            value = email,
            onValueChange = { email = it; localError = null },
            placeholder = "explorador@correo.com",
            keyboardType = KeyboardType.Email,
            enabled = !isLoading
        )

        EchoAuthField(
            label = "Contraseña",
            value = password,
            onValueChange = { password = it; localError = null },
            placeholder = "••••••••",
            isPassword = true,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                val trimmedEmail = email.trim()
                when {
                    trimmedEmail.isBlank() || !trimmedEmail.contains("@") ->
                        localError = "Ingresa un correo electrónico válido."
                    password.isBlank() ->
                        localError = "Ingresa tu contraseña."
                    else -> {
                        localError = null
                        onSubmit(trimmedEmail, password)
                    }
                }
            },
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = EchoButtonBg,
                contentColor = EchoOnAccent,
                disabledContainerColor = EchoButtonBg.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = EchoOnAccent,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = "Iniciar sesión",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        TextButton(
            onClick = onSwitchToRegister,
            enabled = !isLoading,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "¿No tienes cuenta? Crear cuenta",
                color = EchoMuted,
                fontSize = 13.sp
            )
        }
    }
}

/**
 * Ventana para crear una cuenta nueva (nombre, correo, contraseña y confirmación).
 * Valida los campos y que ambas contraseñas coincidan antes de enviar.
 *
 * @param onSubmit recibe nombre, correo y contraseña ya validados.
 * @param isLoading muestra el indicador de carga y bloquea los campos.
 * @param errorMessage error que regresó Firebase, por ejemplo correo ya registrado.
 */
@Composable
fun RegisterDialog(
    onDismiss: () -> Unit,
    onSwitchToLogin: () -> Unit,
    onSubmit: (nombre: String, email: String, password: String) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val activeError = errorMessage ?: localError

    EchoAuthDialogContainer(
        eyebrow = "NUEVA CUENTA",
        title = "Crear cuenta",
        subtitle = "Registra tu cuenta para sincronizar tu partida guardada.",
        onDismiss = onDismiss
    ) {
        if (activeError != null) {
            EchoFormBanner(text = activeError, isError = true)
        }

        EchoAuthField(
            label = "Nombre de explorador",
            value = nombre,
            onValueChange = { nombre = it; localError = null },
            placeholder = "Kael",
            enabled = !isLoading
        )

        EchoAuthField(
            label = "Correo electrónico",
            value = email,
            onValueChange = { email = it; localError = null },
            placeholder = "explorador@correo.com",
            keyboardType = KeyboardType.Email,
            enabled = !isLoading
        )

        EchoAuthField(
            label = "Contraseña",
            value = password,
            onValueChange = { password = it; localError = null },
            placeholder = "Mínimo 6 caracteres",
            isPassword = true,
            enabled = !isLoading
        )

        EchoAuthField(
            label = "Confirmar contraseña",
            value = confirmPassword,
            onValueChange = { confirmPassword = it; localError = null },
            placeholder = "Repite tu contraseña",
            isPassword = true,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                val trimmedName = nombre.trim()
                val trimmedEmail = email.trim()
                when {
                    trimmedName.isBlank() ->
                        localError = "Escribe un nombre de explorador."
                    trimmedEmail.isBlank() || !trimmedEmail.contains("@") ->
                        localError = "Ingresa un correo electrónico válido."
                    password.length < 6 ->
                        localError = "La contraseña debe tener al menos 6 caracteres."
                    password != confirmPassword ->
                        localError = "Las contraseñas no coinciden."
                    else -> {
                        localError = null
                        onSubmit(trimmedName, trimmedEmail, password)
                    }
                }
            },
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = EchoButtonBg,
                contentColor = EchoOnAccent,
                disabledContainerColor = EchoButtonBg.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = EchoOnAccent,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = "Crear cuenta",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        TextButton(
            onClick = onSwitchToLogin,
            enabled = !isLoading,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "¿Ya tienes cuenta? Iniciar sesión",
                color = EchoMuted,
                fontSize = 13.sp
            )
        }
    }
}

// COMPONENTES INTERNOS DEL MODAL ==========================================================

/**
 * Marco común de las dos ventanas: fondo, borde, título y botón para cerrar.
 */
@Composable
private fun EchoAuthDialogContainer(
    eyebrow: String,
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(EchoSurface)
                .border(1.dp, EchoLineStrong, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EchoEyebrow(eyebrow)
                    Text(
                        text = "✕",
                        color = EchoMuted,
                        fontSize = 20.sp,
                        modifier = Modifier
                            .clickable(onClick = onDismiss)
                            .padding(4.dp)
                    )
                }

                Text(
                    text = title,
                    color = EchoPaper,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = subtitle,
                    color = EchoMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(4.dp))
                content()
            }
        }
    }
}

/**
 * Campo de texto con etiqueta; si es de contraseña oculta los caracteres.
 */
@Composable
private fun EchoAuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    enabled: Boolean = true
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            color = EchoPaper,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            placeholder = {
                Text(text = placeholder, color = EchoMuted.copy(alpha = 0.6f), fontSize = 14.sp)
            },
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            trailingIcon = if (isPassword) {
                {
                    Text(
                        text = if (passwordVisible) "Ocultar" else "Ver",
                        color = EchoAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { passwordVisible = !passwordVisible }
                            .padding(horizontal = 10.dp)
                    )
                }
            } else null,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = EchoInputBg,
                unfocusedContainerColor = EchoInputBg,
                disabledContainerColor = EchoInputBg.copy(alpha = 0.6f),
                focusedBorderColor = EchoAccent,
                unfocusedBorderColor = Color(0x557397A5),
                focusedTextColor = EchoPaper,
                unfocusedTextColor = EchoPaper,
                cursorColor = EchoAccent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Aviso de color dentro del formulario para mostrar errores.
 */
@Composable
private fun EchoFormBanner(
    text: String,
    isError: Boolean
) {
    val bgColor = if (isError) EchoErrorBg else EchoOkBg
    val borderColor = if (isError) EchoErrorAccent else EchoAccent
    val textColor = if (isError) EchoErrorText else EchoPaper

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(6.dp))
            .height(IntrinsicSize.Min)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(borderColor)
        )
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}
