package com.example.gestortareas.logic

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object DireccionServidor {

    // Dirección de clase. Se puede cambiar desde Configuración
    const val PREDETERMINADA = "http://192.168.1.118:3000/"

    fun esValida(texto: String): Boolean {
        val url = texto.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return false
        }
        return url.toHttpUrlOrNull() != null
    }

    // Retrofit necesita que la dirección termine en "/"
    fun normalizar(texto: String): String {
        val url = texto.trim()
        return if (url.endsWith("/")) url else "$url/"
    }
}