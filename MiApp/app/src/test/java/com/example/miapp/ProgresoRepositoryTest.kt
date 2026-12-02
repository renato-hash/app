package com.example.miapp

import com.example.miapp.data.remote.ProgresoApiService
import com.example.miapp.model.ProgresoRemote
import com.example.miapp.repository.ProgresoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class ProgresoRepositoryTest {

    private lateinit var apiMock: ProgresoApiService
    private lateinit var repository: ProgresoRepository

    private val progresoEjemplo = ProgresoRemote(
        id = 1L,
        estudianteFicticio = "Estudiante 2°B - N°01",
        codigoOa = "OA-01",
        tituloOa = "Lectura Comprensiva",
        asignatura = "Lenguaje y Comunicación",
        intentoNumero = 1,
        puntajeObtenido = 3,
        puntajeTotal = 3,
        porcentajeAvance = 100,
        detalleRespuestas = "P1: Correcta | P2: Correcta | P3: Correcta",
        marcaTiempo = "02-12-2026 06:00"
    )

    @Before
    fun setUp() {
        apiMock = mockk()
        repository = ProgresoRepository(apiMock)
    }

    @Test
    fun `obtenerProgresos retorna lista desde la API correctamente`() = runTest {
        coEvery { apiMock.listarProgresos() } returns listOf(progresoEjemplo)

        val resultado = repository.obtenerProgresos()

        assertEquals(1, resultado.size)
        assertEquals("OA-01", resultado[0].codigoOa)
        coVerify(exactly = 1) { apiMock.listarProgresos() }
    }

    @Test
    fun `guardarProgreso envia objeto y retorna progreso creado`() = runTest {
        coEvery { apiMock.crearProgreso(progresoEjemplo) } returns progresoEjemplo

        val resultado = repository.guardarProgreso(progresoEjemplo)

        assertEquals(1L, resultado.id)
        assertEquals(100, resultado.porcentajeAvance)
        coVerify(exactly = 1) { apiMock.crearProgreso(progresoEjemplo) }
    }

    @Test
    fun `actualizarProgreso modifica registro y retorna actualizado`() = runTest {
        val actualizado = progresoEjemplo.copy(observacionDocente = "Excelente trabajo", validadoPorDocente = true)
        coEvery { apiMock.actualizarProgreso(1L, actualizado) } returns actualizado

        val resultado = repository.actualizarProgreso(1L, actualizado)

        assertEquals("Excelente trabajo", resultado.observacionDocente)
        assertTrue(resultado.validadoPorDocente)
        coVerify(exactly = 1) { apiMock.actualizarProgreso(1L, actualizado) }
    }

    @Test
    fun `eliminarProgreso retorna true cuando la respuesta HTTP es exitosa`() = runTest {
        coEvery { apiMock.eliminarProgreso(1L) } returns Response.success(Unit)

        val eliminado = repository.eliminarProgreso(1L)

        assertTrue(eliminado)
        coVerify(exactly = 1) { apiMock.eliminarProgreso(1L) }
    }

    @Test
    fun `eliminarProgreso retorna false cuando la respuesta HTTP falla`() = runTest {
        coEvery { apiMock.eliminarProgreso(99L) } returns Response.error(404, mockk(relaxed = true))

        val eliminado = repository.eliminarProgreso(99L)

        assertFalse(eliminado)
    }
}