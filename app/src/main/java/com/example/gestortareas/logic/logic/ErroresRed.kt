package com.example.gestortareas.logic

import java.io.IOException

object ErroresRed {

    // true cuando el problema es de conexión (sin internet, servidor apagado, tiempo agotado)
    fun esFalloDeConexion(e: Exception): Boolean {
        return e is IOException
    }
}