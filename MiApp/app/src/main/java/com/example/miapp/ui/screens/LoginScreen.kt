package com.example.miapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miapp.data.remote.MicroservicesClient
import com.example.miapp.model.UsuarioRemote
import com.example.miapp.viewmodel.LoginViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginExitoso: (String) -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    var showRegistroDialog by remember { mutableStateOf(false) }
    var showRecuperarDialog by remember { mutableStateOf(false) }
    var mensajeInformativo by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("MPAZ PRO • Plataforma Escolar", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Iniciar Sesión",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Ingresa con tu cuenta de estudiante o docente",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = loginViewModel.usuario,
                onValueChange = {
                    loginViewModel.onUsuarioChange(it)
                    mensajeInformativo = null
                },
                label = { Text("Usuario") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                isError = loginViewModel.errorUsuario != null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            loginViewModel.errorUsuario?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = loginViewModel.clave,
                onValueChange = {
                    loginViewModel.onClaveChange(it)
                    mensajeInformativo = null
                },
                label = { Text("Contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                isError = loginViewModel.errorClave != null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            loginViewModel.errorClave?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            loginViewModel.errorGeneral?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            mensajeInformativo?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = { loginViewModel.validarEIngresar(onLoginExitoso) },
                enabled = !loginViewModel.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (loginViewModel.cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Ingresar", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { showRegistroDialog = true }) {
                    Text("Crear cuenta")
                }
                TextButton(onClick = { showRecuperarDialog = true }) {
                    Text("¿Olvidaste tu clave?")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Acceso rápido por perfil:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { loginViewModel.autocompletarCredenciales("admin") },
                    label = { Text("Admin") }
                )
                AssistChip(
                    onClick = { loginViewModel.autocompletarCredenciales("utp") },
                    label = { Text("UTP") }
                )
                AssistChip(
                    onClick = { loginViewModel.autocompletarCredenciales("docente") },
                    label = { Text("Docente") }
                )
                AssistChip(
                    onClick = { loginViewModel.autocompletarCredenciales("estudiante") },
                    label = { Text("Alumno") }
                )
            }
        }
    }

    // Diálogo de Registro de Nuevo Usuario
    if (showRegistroDialog) {
        var regNombre by remember { mutableStateOf("") }
        var regUser by remember { mutableStateOf("") }
        var regEmail by remember { mutableStateOf("") }
        var regPass by remember { mutableStateOf("") }
        var regRol by remember { mutableStateOf("ESTUDIANTE") }
        var regError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showRegistroDialog = false },
            title = { Text("Crear Nueva Cuenta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = regNombre,
                        onValueChange = { regNombre = it },
                        label = { Text("Nombre completo") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = regUser,
                        onValueChange = { regUser = it },
                        label = { Text("Nombre de usuario") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = regEmail,
                        onValueChange = { regEmail = it },
                        label = { Text("Correo electrónico") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = regPass,
                        onValueChange = { regPass = it },
                        label = { Text("Contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = regRol == "ESTUDIANTE",
                            onClick = { regRol = "ESTUDIANTE" },
                            label = { Text("Alumno") }
                        )
                        FilterChip(
                            selected = regRol == "DOCENTE",
                            onClick = { regRol = "DOCENTE" },
                            label = { Text("Docente") }
                        )
                    }
                    regError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (regNombre.isBlank() || regUser.isBlank() || regPass.length < 4) {
                        regError = "Completa todos los campos (clave mín. 4 caracteres)"
                        return@Button
                    }
                    scope.launch {
                        try {
                            val nuevo = UsuarioRemote(
                                username = regUser.trim(),
                                password = regPass.trim(),
                                nombreCompleto = regNombre.trim(),
                                email = regEmail.trim().ifBlank { "${regUser.trim()}@colegio.cl" },
                                rol = regRol,
                                cursoAsignado = "2° Básico"
                            )
                            val res = MicroservicesClient.authApi.registrar(nuevo)
                            if (res.isSuccessful) {
                                loginViewModel.onUsuarioChange(regUser.trim())
                                loginViewModel.onClaveChange(regPass.trim())
                                mensajeInformativo = "Cuenta creada correctamente. Presiona Ingresar."
                                showRegistroDialog = false
                            } else {
                                regError = "Ese nombre de usuario ya está en uso"
                            }
                        } catch (_: Exception) {
                            regError = "No se pudo conectar con el servicio escolar"
                        }
                    }
                }) {
                    Text("Registrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegistroDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo de Recuperación de Contraseña
    if (showRecuperarDialog) {
        var recUser by remember { mutableStateOf(loginViewModel.usuario) }
        var nuevaClave by remember { mutableStateOf("") }
        var recError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showRecuperarDialog = false },
            title = { Text("Recuperar Contraseña") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = recUser,
                        onValueChange = { recUser = it },
                        label = { Text("Tu usuario") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = nuevaClave,
                        onValueChange = { nuevaClave = it },
                        label = { Text("Nueva contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    recError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (recUser.isBlank() || nuevaClave.length < 4) {
                        recError = "Ingresa tu usuario y una clave de al menos 4 caracteres"
                        return@Button
                    }
                    scope.launch {
                        try {
                            val res = MicroservicesClient.authApi.recuperarPassword(
                                mapOf("username" to recUser.trim(), "nuevaPassword" to nuevaClave.trim())
                            )
                            if (res.isSuccessful) {
                                loginViewModel.onUsuarioChange(recUser.trim())
                                loginViewModel.onClaveChange(nuevaClave.trim())
                                mensajeInformativo = "Contraseña actualizada. Presiona Ingresar."
                                showRecuperarDialog = false
                            } else {
                                recError = "Usuario no encontrado"
                            }
                        } catch (_: Exception) {
                            recError = "No se pudo conectar con el servicio escolar"
                        }
                    }
                }) {
                    Text("Actualizar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecuperarDialog = false }) { Text("Cancelar") }
            }
        )
    }
}