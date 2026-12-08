package com.example.gestortareas

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.gestortareas.data.AppDatabase
import com.example.gestortareas.data.TaskEntity
import com.example.gestortareas.logic.Opciones
import com.example.gestortareas.logic.Validador
import com.example.gestortareas.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskFormActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_task_form)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val userId = intent.getIntExtra("userId", -1)
        val taskId = intent.getIntExtra("taskId", -1)

        val tvTituloForm = findViewById<TextView>(R.id.tvTituloForm)
        val etTitulo = findViewById<EditText>(R.id.etTitulo)
        val etDescripcion = findViewById<EditText>(R.id.etDescripcion)
        val spPrioridad = findViewById<Spinner>(R.id.spPrioridad)
        val spCategoria = findViewById<Spinner>(R.id.spCategoria)
        val tvEstado = findViewById<TextView>(R.id.tvEstado)
        val spEstado = findViewById<Spinner>(R.id.spEstado)
        val swUrgente = findViewById<SwitchCompat>(R.id.swUrgente)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnEliminar = findViewById<Button>(R.id.btnEliminar)

        val repo = TaskRepository(AppDatabase.getInstance(this).taskDao())

        val prioridades = Opciones.prioridades
        val categorias = Opciones.categorias
        val estados = Opciones.estados
        spPrioridad.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, prioridades)
        spCategoria.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categorias)
        spEstado.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, estados)

        var tareaActual: TaskEntity? = null

        // Si llega un taskId, estamos editando una tarea que ya existe
        if (taskId != -1) {
            tvTituloForm.text = "Editar tarea"
            tvEstado.visibility = View.VISIBLE
            spEstado.visibility = View.VISIBLE
            btnEliminar.visibility = View.VISIBLE

            lifecycleScope.launch {
                val tarea = repo.obtener(taskId, userId)
                if (tarea == null) {
                    finish()
                } else {
                    tareaActual = tarea
                    etTitulo.setText(tarea.titulo)
                    etDescripcion.setText(tarea.descripcion)
                    spPrioridad.setSelection(prioridades.indexOf(tarea.prioridad))
                    spCategoria.setSelection(categorias.indexOf(tarea.categoria))
                    spEstado.setSelection(estados.indexOf(tarea.estado))
                    swUrgente.isChecked = tarea.urgente
                }
            }
        }

        btnGuardar.setOnClickListener {
            val titulo = etTitulo.text.toString().trim()
            val descripcion = etDescripcion.text.toString().trim()

            val errorTitulo = Validador.validarTitulo(titulo)
            if (errorTitulo != null) {
                etTitulo.error = errorTitulo
            } else {
                val actual = tareaActual
                lifecycleScope.launch {
                    if (actual == null) {
                        repo.crear(
                            TaskEntity(
                                titulo = titulo,
                                descripcion = descripcion,
                                prioridad = spPrioridad.selectedItem.toString(),
                                categoria = spCategoria.selectedItem.toString(),
                                urgente = swUrgente.isChecked,
                                estado = "Pendiente",
                                userId = userId
                            )
                        )
                        Toast.makeText(this@TaskFormActivity, "Tarea guardada", Toast.LENGTH_SHORT).show()
                    } else {
                        repo.actualizar(
                            actual.copy(
                                titulo = titulo,
                                descripcion = descripcion,
                                prioridad = spPrioridad.selectedItem.toString(),
                                categoria = spCategoria.selectedItem.toString(),
                                urgente = swUrgente.isChecked,
                                estado = spEstado.selectedItem.toString()
                            )
                        )
                        Toast.makeText(this@TaskFormActivity, "Tarea actualizada", Toast.LENGTH_SHORT).show()
                    }
                    finish()
                }
            }
        }

        btnEliminar.setOnClickListener {
            val actual = tareaActual
            if (actual != null) {
                AlertDialog.Builder(this)
                    .setTitle("Eliminar tarea")
                    .setMessage("¿Seguro que quieres eliminar esta tarea?")
                    .setPositiveButton("Sí") { _, _ ->
                        lifecycleScope.launch {
                            repo.eliminar(actual)
                            Toast.makeText(this@TaskFormActivity, "Tarea eliminada", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        }
    }
}

// Actualizacion 3 de Marisol