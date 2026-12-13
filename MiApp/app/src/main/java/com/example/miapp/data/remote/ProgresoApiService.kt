package com.example.miapp.data.remote

import com.example.miapp.model.EstadisticasRemote
import com.example.miapp.model.ProgresoRemote
import retrofit2.Response
import retrofit2.http.*

interface ProgresoApiService {

    @GET("progreso")
    suspend fun listarProgresos(): List<ProgresoRemote>

    @GET("progreso/estadisticas")
    suspend fun obtenerEstadisticas(): EstadisticasRemote

    @POST("progreso")
    suspend fun crearProgreso(@Body progreso: ProgresoRemote): ProgresoRemote

    @PUT("progreso/{id}")
    suspend fun actualizarProgreso(
        @Path("id") id: Long,
        @Body progreso: ProgresoRemote
    ): ProgresoRemote

    @DELETE("progreso/{id}")
    suspend fun eliminarProgreso(@Path("id") id: Long): Response<Unit>
}