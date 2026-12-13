package com.example.miapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miapp.data.OaEntity
import com.example.miapp.viewmodel.OaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioOaScreen(
    onGuardarOa: (OaEntity) -> Unit,
    onVolver: () -> Unit,
    oaViewModel: OaViewModel = viewModel()
) {
    val context = LocalContext.current

    var codigo by remember { mutableStateOf("") }
    var titulo by remember { mutableStateOf("") }
    var intentosStr by remember { mutableStateOf("3") }
    var fecha by remember { mutableStateOf("2026-12-15") }
    var requiereAudio by remember { mutableStateOf(true) }
    var publicadoInmediato by remember { mutableStateOf(true) }
    var descripcion by remember { mutableStateOf("") }

    // Recurso nativo: Cámara y Galería con permisos en tiempo de ejecución
    var fotoCapturada by remember { mutableStateOf<Bitmap?>(null) }
    var imagenGaleriaUri by remember { mutableStateOf<Uri?>(null) }
    var estadoMultimedia by remember { mutableStateOf("Sin material visual adjunto") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoCapturada = bitmap
            imagenGaleriaUri = null
            estadoMultimedia = "Fotografía capturada con cámara del dispositivo"
        }
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            cameraLauncher.launch(null)
        } else {
            estadoMultimedia = "Permiso de cámara denegado por el usuario"
        }
    }

    val galeriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            imagenGaleriaUri = uri
            fotoCapturada = null
            estadoMultimedia = "Imagen seleccionada desde la galería"
        }
    }

    val asignaturas = listOf(
        "Lenguaje y Comunicación",
        "Matemáticas",
        "Ciencias Naturales",
        "Historia y Geografía"
    )
    var asignaturaSeleccionada by remember { mutableStateOf(asignaturas[0]) }
    var expAsignatura by remember { mutableStateOf(false) }
    var errorMensaje by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Jefatura UTP • Nueva Actividad",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (errorMensaje.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMensaje,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        OutlinedTextField(
            value = codigo,
            onValueChange = { codigo = it; errorMensaje = "" },
            label = { Text("Código de la Actividad (Ej: OA-05)") },
            isError = errorMensaje.contains("código", ignoreCase = true),
            trailingIcon = {
                if (errorMensaje.contains("código", ignoreCase = true)) {
                    Icon(Icons.Default.Warning, contentDescription = "Error", tint = Color.Red)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it; errorMensaje = "" },
            label = { Text("Título de la Actividad") },
            isError = errorMensaje.contains("título", ignoreCase = true),
            trailingIcon = {
                if (errorMensaje.contains("título", ignoreCase = true)) {
                    Icon(Icons.Default.Warning, contentDescription = "Error", tint = Color.Red)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = intentosStr,
            onValueChange = { intentosStr = it; errorMensaje = "" },
            label = { Text("Límite de Intentos Permitidos") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = errorMensaje.contains("intentos", ignoreCase = true),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = fecha,
            onValueChange = { fecha = it; errorMensaje = "" },
            label = { Text("Fecha de Disponibilidad (AAAA-MM-DD)") },
            isError = errorMensaje.contains("fecha", ignoreCase = true),
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = expAsignatura,
            onExpandedChange = { expAsignatura = !expAsignatura }
        ) {
            OutlinedTextField(
                value = asignaturaSeleccionada,
                onValueChange = {},
                readOnly = true,
                label = { Text("Asignatura") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expAsignatura) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expAsignatura,
                onDismissRequest = { expAsignatura = false }
            ) {
                asignaturas.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            asignaturaSeleccionada = item
                            expAsignatura = false
                        }
                    )
                }
            }
        }

        // Tarjeta de Recurso Nativo: Cámara y Galería
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Material Visual de Apoyo (Opcional)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = estadoMultimedia,
                    style = MaterialTheme.typography.bodySmall
                )
                fotoCapturada?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Vista previa capturada",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val permiso = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                            if (permiso == PackageManager.PERMISSION_GRANTED) {
                                cameraLauncher.launch(null)
                            } else {
                                permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tomar Foto")
                    }
                    OutlinedButton(
                        onClick = { galeriaLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Galería")
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = requiereAudio,
                onCheckedChange = { requiereAudio = it }
            )
            Text(text = "Incluir lectura por voz (Audio para 2.° Básico)")
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Publicar actividad inmediatamente")
            Switch(
                checked = publicadoInmediato,
                onCheckedChange = { publicadoInmediato = it }
            )
        }

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Instrucciones para el estudiante") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onVolver) {
                Text("Volver")
            }

            Button(onClick = {
                oaViewModel.validarYGuardarOa(
                    codigo = codigo,
                    titulo = titulo,
                    intentosStr = intentosStr,
                    fecha = fecha,
                    requiereAudio = requiereAudio,
                    publicadoInmediato = publicadoInmediato,
                    asignatura = asignaturaSeleccionada,
                    descripcion = descripcion,
                    onExito = { nuevoOa ->
                        onGuardarOa(nuevoOa)
                    },
                    onError = { mensajeError ->
                        errorMensaje = mensajeError
                    }
                )
            }) {
                Text("Guardar y Publicar")
            }
        }
    }
}