package com.example.gestortareas.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.gestortareas.logic.DireccionServidor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferencias_app")

class PreferencesManager(private val context: Context) {

    companion object {
        // Sesión
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")

        // Configuración
        val MODO_OSCURO = booleanPreferencesKey("modo_oscuro")
        val NOTIFICACIONES = booleanPreferencesKey("notificaciones")
        val IDIOMA = stringPreferencesKey("idioma")
        val SERVIDOR = stringPreferencesKey("servidor")
    }

    // Lectura de la sesión
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences -> preferences[IS_LOGGED_IN] ?: false }
    val userId: Flow<Int?> = context.dataStore.data.map { preferences -> preferences[USER_ID] }
    val userName: Flow<String?> = context.dataStore.data.map { preferences -> preferences[USER_NAME] }

    // Lectura de la configuración (con su valor predeterminado)
    val modoOscuro: Flow<Boolean> = context.dataStore.data.map { preferences -> preferences[MODO_OSCURO] ?: false }
    val notificaciones: Flow<Boolean> = context.dataStore.data.map { preferences -> preferences[NOTIFICACIONES] ?: true }
    val idioma: Flow<String> = context.dataStore.data.map { preferences -> preferences[IDIOMA] ?: "es" }
    val servidor: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SERVIDOR] ?: DireccionServidor.PREDETERMINADA
    }

    // Sesión
    suspend fun saveSession(userId: Int, userName: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID] = userId
            preferences[USER_NAME] = userName
            preferences[IS_LOGGED_IN] = true
        }
    }

    // Cierra la sesión pero conserva la configuración
    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences.remove(USER_ID)
            preferences.remove(USER_NAME)
            preferences.remove(IS_LOGGED_IN)
        }
    }

    // Configuración
    suspend fun guardarModoOscuro(activado: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[MODO_OSCURO] = activado
        }
    }

    suspend fun guardarNotificaciones(activadas: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICACIONES] = activadas
        }
    }

    suspend fun guardarIdioma(idioma: String) {
        context.dataStore.edit { preferences ->
            preferences[IDIOMA] = idioma
        }
    }

    suspend fun guardarServidor(direccion: String) {
        context.dataStore.edit { preferences ->
            preferences[SERVIDOR] = direccion
        }
    }

    // Vuelve a los valores predeterminados (no toca la sesión ni la dirección del servidor)
    suspend fun restablecer() {
        context.dataStore.edit { preferences ->
            preferences.remove(MODO_OSCURO)
            preferences.remove(NOTIFICACIONES)
            preferences.remove(IDIOMA)
        }
    }
}