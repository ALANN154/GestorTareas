package com.example.gestortareas.repository

import com.example.gestortareas.data.TaskDao
import com.example.gestortareas.data.TaskEntity

class TaskRepository(private val taskDao: TaskDao) {

    suspend fun buscar(
        userId: Int,
        texto: String,
        estado: String,
        prioridad: String,
        categoria: String,
        orden: String
    ): List<TaskEntity> {
        return taskDao.buscarTareas(userId, texto, estado, prioridad, categoria, orden)
    }

    suspend fun obtener(id: Int, userId: Int): TaskEntity? {
        return taskDao.getTaskById(id, userId)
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