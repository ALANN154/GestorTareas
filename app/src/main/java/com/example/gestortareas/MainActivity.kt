package com.example.gestortareas

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.gestortareas.data.AppDatabase
import com.example.gestortareas.data.PreferencesManager
import com.example.gestortareas.logic.Validador
import com.example.gestortareas.repository.UserRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var lastShakeTime = 0L
    private val shakeThreshold = 25f

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Sensor (acelerómetro)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val btnCrearCuenta = findViewById<Button>(R.id.btnCrearCuenta)

        val repo = UserRepository(AppDatabase.getInstance(this).userDao())
        val prefs = PreferencesManager(this)

        // Si ya hay una sesión guardada, entra directo a las tareas
        lifecycleScope.launch {
            val logueado = prefs.isLoggedIn.first()
            val idGuardado = prefs.userId.first()
            val nombreGuardado = prefs.userName.first()
            if (logueado && idGuardado != null) {
                irATareas(idGuardado, nombreGuardado ?: "")
            }
        }

        btnCrearCuenta.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnIniciarSesion.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            val error = Validador.validarLogin(email, password)
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // La contraseña se revisa en el teléfono, porque el servidor no tiene login
            btnIniciarSesion.isEnabled = false
            lifecycleScope.launch {
                try {
                    val usuario = repo.login(email, password)
                    if (usuario == null) {
                        Toast.makeText(this@MainActivity, getString(R.string.credenciales_incorrectas), Toast.LENGTH_SHORT).show()
                    } else {
                        prefs.saveSession(usuario.id, usuario.nombre)
                        irATareas(usuario.id, usuario.nombre)
                    }
                } finally {
                    btnIniciarSesion.isEnabled = true
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            val x = it.values[0]
            val y = it.values[1]
            val z = it.values[2]

            val acceleration = sqrt(x * x + y * y + z * z)
            val currentTime = System.currentTimeMillis()

            if (acceleration > shakeThreshold && currentTime - lastShakeTime > 1000) {
                lastShakeTime = currentTime
                showShakeConfirmation()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se necesita
    }

    private fun showShakeConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Agitaste el teléfono")
            .setMessage("¿Quieres limpiar los campos del login?")
            .setPositiveButton("Sí") { _, _ ->
                etEmail.text.clear()
                etPassword.text.clear()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun irATareas(userId: Int, nombre: String) {
        val intent = Intent(this, TaskListActivity::class.java)
        intent.putExtra("userId", userId)
        intent.putExtra("nombre", nombre)
        startActivity(intent)
        finish()
    }
}