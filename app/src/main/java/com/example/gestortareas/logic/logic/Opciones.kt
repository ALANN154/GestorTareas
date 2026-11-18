package com.example.gestortareas.logic

object Opciones {
    val prioridades = listOf("Alta", "Media", "Baja")
    val categorias = listOf("Escuela", "Personal", "Trabajo", "Otro")
    val estados = listOf("Pendiente", "En progreso", "Completada")

    val filtroEstados = listOf("Todos") + estados
    val filtroPrioridades = listOf("Todas") + prioridades
    val filtroCategorias = listOf("Todas") + categorias
    val ordenes = listOf("Más recientes", "Prioridad", "Nombre")
}