package com.example.miapp.data.remote

import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ProgresoRetrofitInstance {
    private const val BASE_URL = "http://10.0.2.2:9093/"
    private var cachedToken: String? = null

    private fun obtenerToken(): String? {
        cachedToken?.let { return it }
        return try {
            val client = OkHttpClient()
            val mediaType = MediaType.parse("application/json; charset=utf-8")
            val jsonBody = RequestBody.create(mediaType, """{"username":"admin","password":"1234"}""")
            val request = Request.Builder()
                .url("${BASE_URL}auth/login")
                .post(jsonBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyStr = response.body()?.string() ?: return null
                    val token = JSONObject(bodyStr).optString("token", "")
                    if (token.isNotBlank()) {
                        cachedToken = token
                        token
                    } else null
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = obtenerToken()
                val reqBuilder = chain.request().newBuilder()
                if (!token.isNullOrBlank()) {
                    reqBuilder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(reqBuilder.build())
            }
            .build()
    }

    val api: ProgresoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProgresoApiService::class.java)
    }
}