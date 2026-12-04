package com.example.gestortareas

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.gestortareas.logic.ErroresRed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class UsuariosActivity : AppCompatActivity() {

    private lateinit var tvEstado: TextView
    private lateinit var lvUsuarios: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_usuarios)

        tvEstado = findViewById(R.id.tvEstado)
        lvUsuarios = findViewById(R.id.lvUsuarios)

        findViewById<Button>(R.id.btnNuevoUsuario).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        cargarUsuarios()
    }

    private fun cargarUsuarios() {
        tvEstado.text = "Cargando usuarios..."

        lifecycleScope.launch {
            try {
                val r = RetrofitClient.api.listarUsuarios()
                Log.d("API", "Código: ${r.code()}")

                if (r.isSuccessful) {
                    val usuarios = r.body().orEmpty()
                    if (usuarios.isEmpty()) {
                        tvEstado.text = "Código ${r.code()} - No hay usuarios registrados"
                    } else {
                        tvEstado.text = "Código ${r.code()} - ${usuarios.size} usuario(s)"
                    }
                    val textos = usuarios.map { "${it.name}\n${it.email}" }
                    lvUsuarios.adapter = ArrayAdapter(
                        this@UsuariosActivity,
                        android.R.layout.simple_list_item_1,
                        textos
                    )
                } else {
                    tvEstado.text = "Error del servidor: ${r.code()}"
                    lvUsuarios.adapter = null
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                if (ErroresRed.esFalloDeConexion(e)) {
                    tvEstado.text = "Sin conexión con el servidor"
                } else {
                    tvEstado.text = "Respuesta inesperada del servidor"
                }
                lvUsuarios.adapter = null
                Log.e("API", "Fallo", e)
            }
        }
    }
}