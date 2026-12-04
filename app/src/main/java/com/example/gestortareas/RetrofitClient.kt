package com.example.gestortareas

import com.example.gestortareas.logic.DireccionServidor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // BASIC solo muestra método, dirección y código. Con BODY se vería la contraseña en Logcat
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Accept", "application/json")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(logging)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var baseUrl: String = DireccionServidor.PREDETERMINADA

    @Volatile
    private var apiActual: ApiService? = null

    val api: ApiService
        get() = apiActual ?: construirApi()

    // Cambia la dirección del servidor. Si no es válida, no cambia nada
    @Synchronized
    fun configurarServidor(direccion: String) {
        val nueva = DireccionServidor.normalizar(direccion)
        if (!DireccionServidor.esValida(nueva)) return

        if (nueva != baseUrl || apiActual == null) {
            baseUrl = nueva
            apiActual = crearApi(nueva)
        }
    }

    @Synchronized
    private fun construirApi(): ApiService {
        val existente = apiActual
        if (existente != null) return existente

        val nueva = crearApi(baseUrl)
        apiActual = nueva
        return nueva
    }

    private fun crearApi(url: String): ApiService {
        return Retrofit.Builder()
            .baseUrl(url)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}