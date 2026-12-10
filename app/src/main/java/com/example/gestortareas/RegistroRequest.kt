package com.example.gestortareas

data class RegistroRequest(
    val name: String,
    val email: String,
    val password: String,
    val photoUrl: String = "https://example.com/foto.png"
)