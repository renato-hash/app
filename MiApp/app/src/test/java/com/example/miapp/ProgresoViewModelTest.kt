package com.example.miapp

import com.example.miapp.model.ProgresoRemote
import com.example.miapp.repository.ProgresoRepository
import com.example.miapp.viewmodel.ProgresoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProgresoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repositoryMock: ProgresoRepository

    private val itemPrueba = ProgresoRemote(
        id = 10L,
        estudianteFicticio = "Estudiante 2°B",
        codigoOa = "OA-02",
        tituloOa = "Números hasta el 50",
        asignatura = "Matemática",
        intentoNumero = 1,
        puntajeObtenido = 2,
        puntajeTotal = 3,
        porcentajeAvance = 66,
        detalleRespuestas = "P1: Correcta | P2: Correcta | P3: Incorrecta",
        marcaTiempo = "02-12-2026 06:15"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repositoryMock = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarProgresos actualiza la lista estatal correctamente`() = runTest {
        coEvery { repositoryMock.obtenerProgresos() } returns listOf(itemPrueba)

        val viewModel = ProgresoViewModel(repositoryMock)
        advanceUntilIdle()

        assertEquals(1, viewModel.progresosList.value.size)
        assertEquals("OA-02", viewModel.progresosList.value[0].codigoOa)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun `cargarProgresos captura excepcion y actualiza mensajeEstado`() = runTest {
        coEvery { repositoryMock.obtenerProgresos() } throws RuntimeException("Sin conexión")

        val viewModel = ProgresoViewModel(repositoryMock)
        advanceUntilIdle()

        assertTrue(viewModel.mensajeEstado.value?.contains("Error al cargar") == true)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun `guardarProgreso sincroniza y actualiza mensaje de exito`() = runTest {
        coEvery { repositoryMock.obtenerProgresos() } returns listOf(itemPrueba)
        coEvery { repositoryMock.guardarProgreso(itemPrueba) } returns itemPrueba

        val viewModel = ProgresoViewModel(repositoryMock)
        advanceUntilIdle()

        viewModel.guardarProgreso(itemPrueba)
        advanceUntilIdle()

        assertEquals("Progreso sincronizado con MySQL", viewModel.mensajeEstado.value)
        coVerify(exactly = 1) { repositoryMock.guardarProgreso(itemPrueba) }
    }

    @Test
    fun `actualizarProgreso cambia estado y muestra confirmacion`() = runTest {
        coEvery { repositoryMock.obtenerProgresos() } returns listOf(itemPrueba)
        coEvery { repositoryMock.actualizarProgreso(10L, itemPrueba) } returns itemPrueba

        val viewModel = ProgresoViewModel(repositoryMock)
        advanceUntilIdle()

        viewModel.actualizarProgreso(10L, itemPrueba)
        advanceUntilIdle()

        assertEquals("Validación actualizada en servidor", viewModel.mensajeEstado.value)
    }

    @Test
    fun `eliminarProgreso borra registro y limpia mensaje al llamar limpiarMensaje`() = runTest {
        coEvery { repositoryMock.obtenerProgresos() } returns emptyList()
        coEvery { repositoryMock.eliminarProgreso(10L) } returns true

        val viewModel = ProgresoViewModel(repositoryMock)
        advanceUntilIdle()

        viewModel.eliminarProgreso(10L)
        advanceUntilIdle()

        assertEquals("Registro eliminado del servidor", viewModel.mensajeEstado.value)

        viewModel.limpiarMensaje()
        assertNull(viewModel.mensajeEstado.value)
    }
}