package com.example.gestortareas.repository

import com.example.gestortareas.data.UserDao
import com.example.gestortareas.data.UserEntity
import java.security.MessageDigest

class UserRepository(private val userDao: UserDao) {

    // Convierte el password en un texto cifrado (hash SHA-256)
    private fun cifrar(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Regresa un mensaje de error, o null si se registró bien
    suspend fun registrar(nombre: String, email: String, password: String): String? {
        if (userDao.buscarPorEmail(email) != null) {
            return "Ese email ya está registrado"
        }
        userDao.insertUser(UserEntity(nombre = nombre, email = email, password = cifrar(password)))
        return null
    }

    suspend fun login(email: String, password: String): UserEntity? {
        return userDao.login(email, cifrar(password))
    }
}