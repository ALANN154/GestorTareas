package com.example.gestortareas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.gestortareas.data.PreferencesManager
import com.example.gestortareas.logic.DireccionServidor
import com.example.gestortareas.repository.ResultadoConexion
import com.example.gestortareas.repository.ServidorRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val swModoOscuro = findViewById<SwitchCompat>(R.id.swModoOscuro)
        val swNotificaciones = findViewById<SwitchCompat>(R.id.swNotificaciones)
        val rgIdioma = findViewById<RadioGroup>(R.id.rgIdioma)
        val etServidor = findViewById<EditText>(R.id.etServidor)
        val btnProbarServidor = findViewById<Button>(R.id.btnProbarServidor)
        val tvEstadoServidor = findViewById<TextView>(R.id.tvEstadoServidor)
        val btnRestablecer = findViewById<Button>(R.id.btnRestablecer)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)

        val prefs = PreferencesManager(this)
        val servidorRepo = ServidorRepository()

        lifecycleScope.launch {
            // Primero se muestra lo que está guardado
            swModoOscuro.isChecked = prefs.modoOscuro.first()
            swNotificaciones.isChecked = prefs.notificaciones.first()
            if (prefs.idioma.first() == "en") {
                rgIdioma.check(R.id.rbIngles)
            } else {
                rgIdioma.check(R.id.rbEspanol)
            }
            // Si la pantalla se recrea, lo que ibas escribiendo se conserva
            if (savedInstanceState == null) {
                etServidor.setText(prefs.servidor.first())
            }

            // Y después se activan los listeners, para que no se disparen al cargar.
            // Solo se guarda: el tema y el idioma se aplican solos desde GestorTareasApp
            swModoOscuro.setOnCheckedChangeListener { _, activado ->
                lifecycleScope.launch {
                    prefs.guardarModoOscuro(activado)
                }
            }

            swNotificaciones.setOnCheckedChangeListener { _, activadas ->
                lifecycleScope.launch {
                    prefs.guardarNotificaciones(activadas)
                }
            }

            rgIdioma.setOnCheckedChangeListener { _, checkedId ->
                val codigo = if (checkedId == R.id.rbIngles) "en" else "es"
                lifecycleScope.launch {
                    prefs.guardarIdioma(codigo)
                }
            }
        }

        btnProbarServidor.setOnClickListener {
            val direccion = etServidor.text.toString().trim()
            if (!DireccionServidor.esValida(direccion)) {
                etServidor.error = getString(R.string.direccion_invalida)
                return@setOnClickListener
            }

            val url = DireccionServidor.normalizar(direccion)
            btnProbarServidor.isEnabled = false
            tvEstadoServidor.text = getString(R.string.probando_conexion)

            lifecycleScope.launch {
                try {
                    prefs.guardarServidor(url)
                    RetrofitClient.configurarServidor(url)
                    etServidor.setText(url)

                    val resultado = servidorRepo.comprobarConexion()
                    tvEstadoServidor.text = when (resultado) {
                        is ResultadoConexion.Conectado ->
                            getString(R.string.servidor_conectado, resultado.codigo)
                        is ResultadoConexion.ErrorServidor ->
                            getString(R.string.servidor_error, resultado.codigo)
                        ResultadoConexion.SinConexion ->
                            getString(R.string.servidor_sin_conexion)
                        ResultadoConexion.ErrorInesperado ->
                            getString(R.string.servidor_error_inesperado)
                    }
                } finally {
                    btnProbarServidor.isEnabled = true
                }
            }
        }

        btnRestablecer.setOnClickListener {
            lifecycleScope.launch {
                prefs.restablecer()
                swNotificaciones.isChecked = true
                swModoOscuro.isChecked = false
                rgIdioma.check(R.id.rbEspanol)
                Toast.makeText(this@SettingsActivity, getString(R.string.config_restablecida), Toast.LENGTH_SHORT).show()
            }
        }

        btnCerrarSesion.setOnClickListener {
            lifecycleScope.launch {
                prefs.logout()
                val intent = Intent(this@SettingsActivity, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
    }
}