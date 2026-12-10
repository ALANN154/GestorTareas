package com.example.gestortareas

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.gestortareas.data.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class GestorTareasApp : Application() {

    // Vive mientras la app esté abierta
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        val prefs = PreferencesManager(this)

        // Aquí se aplican las preferencias, sin bloquear el arranque.
        // Cada vez que cambian en DataStore, se vuelven a aplicar solas.
        appScope.launch {
            prefs.modoOscuro.distinctUntilChanged().collect { oscuro ->
                if (oscuro) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                }
            }
        }

        appScope.launch {
            prefs.idioma.distinctUntilChanged().collect { idioma ->
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(idioma))
            }
        }

        appScope.launch {
            prefs.servidor.distinctUntilChanged().collect { direccion ->
                RetrofitClient.configurarServidor(direccion)
            }
        }
    }
}