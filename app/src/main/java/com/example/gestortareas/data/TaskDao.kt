package com.example.gestortareas.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TaskDao {
    @Insert
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY id DESC")
    suspend fun getTasksByUser(userId: Int): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getTaskById(id: Int, userId: Int): TaskEntity?

    @Query("""
    SELECT * FROM tasks
    WHERE userId = :userId
    AND titulo LIKE '%' || :texto || '%'
    AND (:estado = 'Todos' OR estado = :estado)
    AND (:prioridad = 'Todas' OR prioridad = :prioridad)
    AND (:categoria = 'Todas' OR categoria = :categoria)
    ORDER BY
        CASE WHEN :orden = 'Prioridad' THEN
            CASE prioridad WHEN 'Alta' THEN 1 WHEN 'Media' THEN 2 ELSE 3 END
        END,
        CASE WHEN :orden = 'Nombre' THEN titulo END,
        id DESC
""")
    suspend fun buscarTareas(
        userId: Int,
        texto: String,
        estado: String,
        prioridad: String,
        categoria: String,
        orden: String
    ): List<TaskEntity>
}