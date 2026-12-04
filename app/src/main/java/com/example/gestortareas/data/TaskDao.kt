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

    @Query("SELECT * FROM tasks WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getTaskById(id: Int, userId: Int): TaskEntity?

    // Un filtro en null significa "no filtrar por eso".
    // orden recibe un código interno: PRIORIDAD, NOMBRE o RECIENTES.
    // instr busca el texto tal cual, así que % y _ no funcionan como comodines.
    @Query("""
        SELECT * FROM tasks
        WHERE userId = :userId
        AND (:texto = '' OR instr(lower(titulo), lower(:texto)) > 0)
        AND (:estado IS NULL OR estado = :estado)
        AND (:prioridad IS NULL OR prioridad = :prioridad)
        AND (:categoria IS NULL OR categoria = :categoria)
        ORDER BY
            CASE WHEN :orden = 'PRIORIDAD' THEN
                CASE prioridad WHEN 'Alta' THEN 1 WHEN 'Media' THEN 2 ELSE 3 END
            END,
            CASE WHEN :orden = 'NOMBRE' THEN lower(titulo) END,
            id DESC
    """)
    suspend fun buscarTareas(
        userId: Int,
        texto: String,
        estado: String?,
        prioridad: String?,
        categoria: String?,
        orden: String
    ): List<TaskEntity>

    // Cuántas tareas del usuario tienen ese nombre (sin distinguir mayúsculas).
    // excluirId sirve al editar, para no contar la misma tarea; al crear se manda 0
    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId AND titulo = :titulo COLLATE NOCASE AND id != :excluirId")
    suspend fun contarPorTitulo(userId: Int, titulo: String, excluirId: Int): Int
}