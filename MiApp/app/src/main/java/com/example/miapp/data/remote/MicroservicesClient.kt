package com.example.miapp.data.remote

import com.example.miapp.model.AsignaturaRemote
import com.example.miapp.model.LoginRequest
import com.example.miapp.model.LoginResponse
import com.example.miapp.model.UsuarioRemote
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

object SessionManager {
    var token: String? = null
    var username: String = ""
    var nombreCompleto: String = ""
    var rol: String = ""
    var cursoAsignado: String = "2° Medio A"

    fun iniciarSesion(resp: LoginResponse) {
        token = resp.token
        username = resp.username ?: ""
        nombreCompleto = resp.nombreCompleto ?: resp.username ?: ""
        rol = resp.rol?.uppercase() ?: "ESTUDIANTE"
        cursoAsignado = resp.cursoAsignado ?: "2° Medio A"
    }

    fun cerrarSesion() {
        token = null
        username = ""
        nombreCompleto = ""
        rol = ""
    }
}

interface AuthUsuarioApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/registro")
    suspend fun registrar(@Body usuario: UsuarioRemote): Response<Any>

    @POST("auth/recuperar-password")
    suspend fun recuperarPassword(@Body body: Map<String, String>): Response<Any>

    @GET("usuarios")
    suspend fun listarUsuarios(): List<UsuarioRemote>

    @DELETE("usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long): Response<Unit>
}

interface AcademicoApiService {
    @GET("asignaturas")
    suspend fun listarAsignaturas(): List<AsignaturaRemote>

    @POST("asignaturas")
    suspend fun crearAsignatura(@Body asignatura: AsignaturaRemote): AsignaturaRemote

    @DELETE("asignaturas/{id}")
    suspend fun eliminarAsignatura(@Path("id") id: Long): Response<Unit>
}

object MicroservicesClient {
    private const val URL_AUTH = "http://localhost:9091/"
    private const val URL_ACADEMICO = "http://localhost:9092/"
    private const val URL_PRODUCTO = "http://localhost:9093/"

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val reqBuilder = chain.request().newBuilder()
                val jwt = SessionManager.token
                if (!jwt.isNullOrBlank()) {
                    reqBuilder.addHeader("Authorization", "Bearer $jwt")
                }
                chain.proceed(reqBuilder.build())
            }
            .build()
    }

    val authApi: AuthUsuarioApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_AUTH)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthUsuarioApiService::class.java)
    }

    val academicoApi: AcademicoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_ACADEMICO)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AcademicoApiService::class.java)
    }

    val productoApi: ProgresoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_PRODUCTO)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProgresoApiService::class.java)
    }
}