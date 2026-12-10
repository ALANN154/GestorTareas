package com.example.gestortareas.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: UserEntity)

    // COLLATE NOCASE: el correo no distingue mayúsculas (Alan@x.com es igual a alan@x.com)
    @Query("SELECT * FROM users WHERE email = :email COLLATE NOCASE AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email COLLATE NOCASE LIMIT 1")
    suspend fun buscarPorEmail(email: String): UserEntity?
}