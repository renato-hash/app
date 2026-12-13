package com.example.miapp.data.remote

object ProgresoRetrofitInstance {
    val api: ProgresoApiService
        get() = MicroservicesClient.productoApi
}