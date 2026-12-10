package com.example.gestortareas.repository

import com.example.gestortareas.RetrofitClient
import com.example.gestortareas.logic.ErroresRed
import kotlinx.coroutines.CancellationException

sealed class ResultadoConexion {
    data class Conectado(val codigo: Int) : ResultadoConexion()
    data class ErrorServidor(val codigo: Int) : ResultadoConexion()
    object SinConexion : ResultadoConexion()
    object ErrorInesperado : ResultadoConexion()
}

class ServidorRepository {

    // Petición GET /health: comprueba si el servidor responde
    suspend fun comprobarConexion(): ResultadoConexion {
        return try {
            val respuesta = RetrofitClient.api.comprobarConexion()
            if (respuesta.isSuccessful) {
                ResultadoConexion.Conectado(respuesta.code())
            } else {
                ResultadoConexion.ErrorServidor(respuesta.code())
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e

            if (ErroresRed.esFalloDeConexion(e)) {
                ResultadoConexion.SinConexion
            } else {
                ResultadoConexion.ErrorInesperado
            }
        }
    }
}