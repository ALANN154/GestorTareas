package com.example.gestortareas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.gestortareas.data.AppDatabase
import com.example.gestortareas.logic.Validador
import com.example.gestortareas.repository.UserRepository
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val btnCrearCuenta = findViewById<Button>(R.id.btnCrearCuenta)

        val repo = UserRepository(AppDatabase.getInstance(this).userDao())

        btnCrearCuenta.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        btnIniciarSesion.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            val error = Validador.validarLogin(email, password)
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    val usuario = repo.login(email, password)
                    if (usuario == null) {
                        Toast.makeText(this@MainActivity, "Email o password incorrectos", Toast.LENGTH_SHORT).show()
                    } else {
                        val intent = Intent(this@MainActivity, TaskListActivity::class.java)
                        intent.putExtra("userId", usuario.id)
                        intent.putExtra("nombre", usuario.nombre)
                        startActivity(intent)
                    }
                }
            }
        }
    }
}

// Modificacion de prueba realizada por Marisol
// Actualizacion 1 realizada por Marisol