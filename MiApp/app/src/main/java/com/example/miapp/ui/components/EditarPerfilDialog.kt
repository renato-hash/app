package com.example.miapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.miapp.data.remote.MicroservicesClient
import com.example.miapp.data.remote.SessionManager
import kotlinx.coroutines.launch

@Composable
fun EditarPerfilDialog(
    onDismiss: () -> Unit,
    onPerfilActualizado: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var nombreCompleto by remember { mutableStateOf(SessionManager.nombreCompleto) }
    var nuevaClave by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modificar Mi Perfil") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Usuario: ${SessionManager.username} (${SessionManager.rol})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = nombreCompleto,
                    onValueChange = { nombreCompleto = it },
                    label = { Text("Nombre visible") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = nuevaClave,
                    onValueChange = { nuevaClave = it },
                    label = { Text("Nueva contraseña (opcional)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                errorMsg?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !guardando,
                onClick = {
                    if (nombreCompleto.isBlank()) {
                        errorMsg = "El nombre no puede quedar vacío"
                        return@Button
                    }
                    if (nuevaClave.isNotBlank() && nuevaClave.length < 4) {
                        errorMsg = "La nueva contraseña debe tener al menos 4 caracteres"
                        return@Button
                    }
                    guardando = true
                    scope.launch {
                        try {
                            if (nuevaClave.isNotBlank()) {
                                val resp = MicroservicesClient.authApi.recuperarPassword(
                                    mapOf(
                                        "username" to SessionManager.username,
                                        "nuevaPassword" to nuevaClave.trim()
                                    )
                                )
                                if (!resp.isSuccessful) {
                                    errorMsg = "No se pudo actualizar la contraseña"
                                    guardando = false
                                    return@launch
                                }
                            }
                            SessionManager.nombreCompleto = nombreCompleto.trim()
                            onPerfilActualizado("Perfil actualizado correctamente")
                            onDismiss()
                        } catch (_: Exception) {
                            errorMsg = "Sin conexión con el servicio de usuarios"
                        } finally {
                            guardando = false
                        }
                    }
                }
            ) {
                Text(if (guardando) "Guardando..." else "Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}