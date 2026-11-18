package com.example.gestortareas.logic

import android.util.Patterns

object Validador {

    fun validarRegistro(nombre: String, email: String, password: String): String? {
        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
            return "Llena todos los campos"
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "El email no es válido"
        }
        if (password.length < 4) {
            return "El password debe tener mínimo 4 caracteres"
        }
        return null
    }

    fun validarLogin(email: String, password: String): String? {
        if (email.isEmpty() || password.isEmpty()) {
            return "Llena todos los campos"
        }
        return null
    }

    fun validarTitulo(titulo: String): String? {
        if (titulo.isEmpty()) {
            return "El nombre es obligatorio"
        }
        if (titulo.length > 50) {
            return "El nombre puede tener máximo 50 caracteres"
        }
        return null
    }
}