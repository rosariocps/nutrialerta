package com.example.proyectofinal.api

import com.example.proyectofinal.api.NutriBackendService
import com.example.proyectofinal.api.OpenFoodFactsService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "https://world.openfoodfacts.org/"

    // URL del backend propio desplegado en el cluster Kubernetes de la Escuela
    // Solo accesible via VPN WireGuard o desde la red universitaria
    private const val NUTRI_BACKEND_URL = "http://172.16.10.31:32486/"

    private val userAgentInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .header("User-Agent", "NutriScan/1.0 (Android; proyecto-final)")
            .build()
        chain.proceed(request)
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(userAgentInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val offApi: OpenFoodFactsService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsService::class.java)
    }

    // Cliente para el backend propio en Kubernetes (flujo bidireccional app <-> backend)
    private val nutriBackendClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    val nutriBackendApi: NutriBackendService by lazy {
        Retrofit.Builder()
            .baseUrl(NUTRI_BACKEND_URL)
            .client(nutriBackendClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NutriBackendService::class.java)
    }
}