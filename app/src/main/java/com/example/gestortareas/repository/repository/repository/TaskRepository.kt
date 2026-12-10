package com.example.gestortareas.repository

import com.example.gestortareas.data.TaskDao
import com.example.gestortareas.data.TaskEntity
import com.example.gestortareas.logic.Opciones

class TaskRepository(private val taskDao: TaskDao) {

    // Recibe lo que eligió el usuario en la pantalla y lo convierte
    // a lo que entiende la base de datos
    suspend fun buscar(
        userId: Int,
        texto: String,
        estado: String,
        prioridad: String,
        categoria: String,
        orden: String
    ): List<TaskEntity> {
        return taskDao.buscarTareas(
            userId = userId,
            texto = texto,
            estado = estado.takeUnless { it == Opciones.TODOS },
            prioridad = prioridad.takeUnless { it == Opciones.TODAS },
            categoria = categoria.takeUnless { it == Opciones.TODAS },
            orden = codigoDeOrden(orden)
        )
    }

    private fun codigoDeOrden(orden: String): String {
        return when (orden) {
            Opciones.ORDEN_PRIORIDAD -> "PRIORIDAD"
            Opciones.ORDEN_NOMBRE -> "NOMBRE"
            else -> "RECIENTES"
        }
    }

    suspend fun obtener(id: Int, userId: Int): TaskEntity? {
        return taskDao.getTaskById(id, userId)
    }

    // true si el usuario ya tiene otra tarea con ese nombre
    suspend fun existeTitulo(userId: Int, titulo: String, excluirId: Int): Boolean {
        return taskDao.contarPorTitulo(userId, titulo, excluirId) > 0
    }

    suspend fun crear(tarea: TaskEntity) {
        taskDao.insertTask(tarea)
    }

    suspend fun actualizar(tarea: TaskEntity) {
        taskDao.updateTask(tarea)
    }

    suspend fun eliminar(tarea: TaskEntity) {
        taskDao.deleteTask(tarea)
    }
}