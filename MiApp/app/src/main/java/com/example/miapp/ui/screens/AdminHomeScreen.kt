package com.example.miapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.miapp.data.remote.MicroservicesClient
import com.example.miapp.data.remote.SessionManager
import com.example.miapp.model.EstadisticasRemote
import com.example.miapp.model.UsuarioRemote
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(onCerrarSesion: () -> Unit) {
    val scope = rememberCoroutineScope()
    var usuarios by remember { mutableStateOf<List<UsuarioRemote>>(emptyList()) }
    var stats by remember { mutableStateOf<EstadisticasRemote?>(null) }
    var mostrarDialogo by remember { mutableStateOf(false) }

    fun recargarDatos() {
        scope.launch {
            try {
                usuarios = MicroservicesClient.authApi.listarUsuarios()
                stats = MicroservicesClient.productoApi.obtenerEstadisticas()
            } catch (_: Exception) { }
        }
    }

    LaunchedEffect(Unit) { recargarDatos() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Administrador (${SessionManager.nombreCompleto})") },
                actions = {
                    IconButton(onClick = {
                        SessionManager.cerrarSesion()
                        onCerrarSesion()
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogo = true }) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Usuario")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Resumen Sistema (Microservicio 9093)", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Evaluaciones totales: ${stats?.totalEvaluaciones ?: 0}")
                        Text("Validadas por docente: ${stats?.evaluacionesValidadas ?: 0}")
                        Text("Promedio avance: ${"%.1f".format(stats?.promedioGeneral ?: 0.0)}%")
                    }
                }
            }

            item {
                Text("Usuarios Registrados (Microservicio 9091)", style = MaterialTheme.typography.titleMedium)
            }

            items(usuarios) { user ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${user.nombreCompleto} (${user.rol})", style = MaterialTheme.typography.titleSmall)
                            Text("User: ${user.username} | ${user.email}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (user.id != null && user.username != "admin") {
                            IconButton(onClick = {
                                scope.launch {
                                    MicroservicesClient.authApi.eliminarUsuario(user.id)
                                    recargarDatos()
                                }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        var username by remember { mutableStateOf("") }
        var nombre by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("1234") }
        var rol by remember { mutableStateOf("ESTUDIANTE") }

        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Registrar Usuario (9091)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") })
                    OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre Completo") })
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") })
                    OutlinedTextField(value = rol, onValueChange = { rol = it.uppercase() }, label = { Text("Rol (ADMIN, UTP, DOCENTE, ESTUDIANTE)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        MicroservicesClient.authApi.registrar(
                            UsuarioRemote(username = username, nombreCompleto = nombre, email = email, password = password, rol = rol)
                        )
                        mostrarDialogo = false
                        recargarDatos()
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        )
    }
}