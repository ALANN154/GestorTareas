package com.example.gestortareas

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.gestortareas.data.AppDatabase
import com.example.gestortareas.logic.ErroresRed
import com.example.gestortareas.logic.Validador
import com.example.gestortareas.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnCrearCuenta = findViewById<Button>(R.id.btnCrearCuenta)
        val progreso = findViewById<View>(R.id.progreso)

        val repo = UserRepository(AppDatabase.getInstance(this).userDao())

        btnCrearCuenta.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            val error = Validador.validarRegistro(nombre, email, password)
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Se desactiva el botón para que no se mande dos veces mientras espera
            btnCrearCuenta.isEnabled = false
            progreso.visibility = View.VISIBLE
            lifecycleScope.launch {
                try {
                    // 1. Primero se guarda en el teléfono: con esta cuenta se inicia sesión
                    val errorLocal = repo.registrar(nombre, email, password)
                    if (errorLocal != null) {
                        mostrar(errorLocal)
                        return@launch
                    }

                    // 2. Después se intenta registrar también en el servidor
                    mostrar(registrarEnServidor(nombre, email, password))
                    finish()
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    Log.e("Registro", "Fallo al crear la cuenta", e)
                    mostrar(getString(R.string.error_operacion))
                } finally {
                    btnCrearCuenta.isEnabled = true
                    progreso.visibility = View.GONE
                }
            }
        }
    }

    // Regresa el mensaje que se le muestra al usuario
    private suspend fun registrarEnServidor(nombre: String, email: String, password: String): String {
        return try {
            val r = RetrofitClient.api.registrarUsuario(
                RegistroRequest(name = nombre, email = email, password = password)
            )
            Log.d("API", "Registro código: ${r.code()}")

            when (r.code()) {
                200, 201 -> getString(R.string.cuenta_creada)
                409 -> getString(R.string.cuenta_creada_existia)
                else -> getString(R.string.cuenta_creada_error_servidor, r.code())
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e("API", "Fallo el registro en el servidor", e)

            if (ErroresRed.esFalloDeConexion(e)) {
                getString(R.string.cuenta_creada_sin_conexion)
            } else {
                getString(R.string.cuenta_creada_fallo_servidor)
            }
        }
    }

    private fun mostrar(texto: String) {
        Toast.makeText(this, texto, Toast.LENGTH_LONG).show()
    }
}