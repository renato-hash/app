package com.example.miapp.model

import com.example.miapp.data.ProgresoEntity

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val token: String?,
    val username: String?,
    val nombreCompleto: String?,
    val rol: String?,
    val cursoAsignado: String?,
    val error: String? = null
)

data class UsuarioRemote(
    val id: Long? = null,
    val username: String,
    val nombreCompleto: String,
    val email: String,
    val password: String? = null,
    val rol: String,
    val cursoAsignado: String? = "2° Medio A"
)

data class AsignaturaRemote(
    val id: Long? = null,
    val codigo: String,
    val nombre: String,
    val curso: String,
    val docenteResponsable: String,
    val horasSemanales: Int = 4
)

data class EstadisticasRemote(
    val totalEvaluaciones: Long = 0,
    val evaluacionesValidadas: Long = 0,
    val evaluacionesAprobadas: Long = 0,
    val promedioGeneral: Double = 0.0
)

data class ProgresoRemote(
    val id: Long? = null,
    val estudianteFicticio: String = "Estudiante 2°B - N°01",
    val codigoOa: String,
    val tituloOa: String,
    val asignatura: String,
    val intentoNumero: Int,
    val puntajeObtenido: Int,
    val puntajeTotal: Int,
    val porcentajeAvance: Int,
    val detalleRespuestas: String,
    val marcaTiempo: String,
    val observacionDocente: String = "Sin observaciones registradas",
    val validadoPorDocente: Boolean = false,
    val evidenciaFotoUri: String? = null
)

fun ProgresoEntity.toRemote(): ProgresoRemote {
    return ProgresoRemote(
        id = if (this.id == 0) null else this.id.toLong(),
        estudianteFicticio = this.estudianteFicticio,
        codigoOa = this.codigoOa,
        tituloOa = this.tituloOa,
        asignatura = this.asignatura,
        intentoNumero = this.intentoNumero,
        puntajeObtenido = this.puntajeObtenido,
        puntajeTotal = this.puntajeTotal,
        porcentajeAvance = this.porcentajeAvance,
        detalleRespuestas = this.detalleRespuestas,
        marcaTiempo = this.marcaTiempo,
        observacionDocente = this.observacionDocente,
        validadoPorDocente = this.validadoPorDocente
    )
}