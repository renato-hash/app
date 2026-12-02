package com.example.miapp

import com.example.miapp.viewmodel.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        viewModel = LoginViewModel()
    }

    @Test
    fun `validarEIngresar falla si usuario esta vacio y clave es corta`() {
        var ingresoExitoso = false
        viewModel.onUsuarioChange("")
        viewModel.onClaveChange("12")

        viewModel.validarEIngresar { ingresoExitoso = true }

        assertFalse(ingresoExitoso)
        assertNotNull(viewModel.errorUsuario)
        assertNotNull(viewModel.errorClave)
    }

    @Test
    fun `validarEIngresar tiene exito con credenciales validas`() {
        var ingresoExitoso = false
        viewModel.onUsuarioChange("docente.mpaz")
        viewModel.onClaveChange("1234")
        viewModel.onRecordarChange(true)

        viewModel.validarEIngresar { ingresoExitoso = true }

        assertTrue(ingresoExitoso)
        assertTrue(viewModel.recordarSesion)
        assertNull(viewModel.errorUsuario)
        assertNull(viewModel.errorClave)
    }

    @Test
    fun `modificar usuario limpia error previo`() {
        viewModel.validarEIngresar {}
        assertNotNull(viewModel.errorUsuario)

        viewModel.onUsuarioChange("utp.sanbernardo")
        assertNull(viewModel.errorUsuario)
        assertEquals("utp.sanbernardo", viewModel.usuario)
    }
}