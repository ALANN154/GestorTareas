package com.example.gestortareas

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    // Comprueba que el servidor responde
    @GET("health")
    suspend fun comprobarConexion(): Response<ResponseBody>

    @GET("users")
    suspend fun listarUsuarios(): Response<List<Usuario>>

    @POST("users")
    suspend fun registrarUsuario(@Body usuario: RegistroRequest): Response<Usuario>
}