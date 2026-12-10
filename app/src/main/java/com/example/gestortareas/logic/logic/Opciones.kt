package com.example.gestortareas.logic

object Opciones {

    // Textos "comodín" de los filtros y del orden. Solo existen en la pantalla
    const val TODOS = "Todos"
    const val TODAS = "Todas"
    const val ORDEN_RECIENTES = "Más recientes"
    const val ORDEN_PRIORIDAD = "Prioridad"
    const val ORDEN_NOMBRE = "Nombre"

    // Valores que sí se guardan en la base de datos
    val prioridades = listOf("Alta", "Media", "Baja")
    val categorias = listOf("Escuela", "Personal", "Trabajo", "Otro")
    val estados = listOf("Pendiente", "En progreso", "Completada")

    val filtroEstados = listOf(TODOS) + estados
    val filtroPrioridades = listOf(TODAS) + prioridades
    val filtroCategorias = listOf(TODAS) + categorias
    val ordenes = listOf(ORDEN_RECIENTES, ORDEN_PRIORIDAD, ORDEN_NOMBRE)
}