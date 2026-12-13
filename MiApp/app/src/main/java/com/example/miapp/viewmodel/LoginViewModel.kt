package com.example.miapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miapp.data.remote.MicroservicesClient
import com.example.miapp.data.remote.SessionManager
import com.example.miapp.model.LoginRequest
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    var usuario by mutableStateOf("")
        private set

    var clave by mutableStateOf("")
        private set

    var recordarSesion by mutableStateOf(false)
        private set

    var cargando by mutableStateOf(false)
        private set

    var errorGeneral by mutableStateOf<String?>(null)
        private set

    var errorUsuario by mutableStateOf<String?>(null)
        private set

    var errorClave by mutableStateOf<String?>(null)
        private set

    fun onUsuarioChange(nuevoUsuario: String) {
        usuario = nuevoUsuario
        errorUsuario = null
        errorGeneral = null
    }

    fun onClaveChange(nuevaClave: String) {
        clave = nuevaClave
        errorClave = null
        errorGeneral = null
    }

    fun onRecordarChange(recordar: Boolean) {
        recordarSesion = recordar
    }

    fun autocompletarCredenciales(user: String, pass: String = "1234") {
        usuario = user
        clave = pass
        errorUsuario = null
        errorClave = null
        errorGeneral = null
    }

    fun validarEIngresar(onLoginExitoso: (String) -> Unit) {
        var esValido = true
        if (usuario.isBlank()) {
            errorUsuario = "Ingrese su usuario"
            esValido = false
        }
        if (clave.length < 4) {
            errorClave = "La contraseña debe tener al menos 4 caracteres"
            esValido = false
        }
        if (!esValido) return

        viewModelScope.launch {
            cargando = true
            errorGeneral = null
            try {
                val resp = MicroservicesClient.authApi.login(
                    LoginRequest(username = usuario.trim(), password = clave.trim())
                )
                if (resp.isSuccessful && resp.body()?.token != null) {
                    val body = resp.body()!!
                    SessionManager.iniciarSesion(body)
                    onLoginExitoso(SessionManager.rol)
                } else {
                    errorGeneral = "Credenciales incorrectas o usuario no registrado"
                }
            } catch (e: Exception) {
                errorGeneral = "Sin conexión con Auth (9091). Verifica Docker / adb reverse"
            } finally {
                cargando = false
            }
        }
    }
}