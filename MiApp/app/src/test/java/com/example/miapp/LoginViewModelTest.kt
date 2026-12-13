package com.example.miapp

import com.example.miapp.data.remote.AuthUsuarioApiService
import com.example.miapp.data.remote.MicroservicesClient
import com.example.miapp.data.remote.SessionManager
import com.example.miapp.model.LoginResponse
import com.example.miapp.viewmodel.LoginViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: LoginViewModel
    private lateinit var authApiMock: AuthUsuarioApiService

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        SessionManager.cerrarSesion()
        authApiMock = mockk()
        mockkObject(MicroservicesClient)
        every { MicroservicesClient.authApi } returns authApiMock
        viewModel = LoginViewModel()
    }

    @After
    fun tearDown() {
        unmockkObject(MicroservicesClient)
        Dispatchers.resetMain()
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
    fun `validarEIngresar tiene exito con credenciales validas`() = runTest {
        var rolNavegado = ""
        val respuestaMock = LoginResponse(
            token = "jwt-token-demo",
            username = "docente",
            rol = "DOCENTE",
            nombreCompleto = "Profesor 2° Básico",
            cursoAsignado = "2° Básico"
        )
        coEvery { authApiMock.login(any()) } returns Response.success(respuestaMock)

        viewModel.onUsuarioChange("docente")
        viewModel.onClaveChange("1234")

        viewModel.validarEIngresar { rol -> rolNavegado = rol }
        advanceUntilIdle()

        assertEquals("DOCENTE", rolNavegado)
        assertNull(viewModel.errorUsuario)
        assertNull(viewModel.errorClave)
        assertNull(viewModel.errorGeneral)
    }

    @Test
    fun `modificar usuario limpia error previo`() {
        viewModel.validarEIngresar {}
        assertNotNull(viewModel.errorUsuario)

        viewModel.onUsuarioChange("utp")
        assertNull(viewModel.errorUsuario)
        assertEquals("utp", viewModel.usuario)
    }
}