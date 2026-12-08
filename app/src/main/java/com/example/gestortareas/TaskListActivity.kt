package com.example.gestortareas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.gestortareas.data.AppDatabase
import com.example.gestortareas.data.TaskEntity
import com.example.gestortareas.logic.Opciones
import com.example.gestortareas.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskListActivity : AppCompatActivity() {

    private var userId = -1
    private lateinit var repo: TaskRepository
    private lateinit var lvTareas: ListView
    private lateinit var tvVacio: TextView
    private lateinit var etBuscar: EditText
    private lateinit var spFiltroEstado: Spinner
    private lateinit var spFiltroPrioridad: Spinner
    private lateinit var spFiltroCategoria: Spinner
    private lateinit var spOrden: Spinner
    private var tareas: List<TaskEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_task_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        userId = intent.getIntExtra("userId", -1)
        val nombre = intent.getStringExtra("nombre")

        if (userId == -1) {
            finish()
            return
        }

        repo = TaskRepository(AppDatabase.getInstance(this).taskDao())

        val tvBienvenida = findViewById<TextView>(R.id.tvBienvenida)
        lvTareas = findViewById(R.id.lvTareas)
        tvVacio = findViewById(R.id.tvVacio)
        etBuscar = findViewById(R.id.etBuscar)
        spFiltroEstado = findViewById(R.id.spFiltroEstado)
        spFiltroPrioridad = findViewById(R.id.spFiltroPrioridad)
        spFiltroCategoria = findViewById(R.id.spFiltroCategoria)
        spOrden = findViewById(R.id.spOrden)
        val btnNuevaTarea = findViewById<Button>(R.id.btnNuevaTarea)

        tvBienvenida.text = "Tareas de $nombre"

        spFiltroEstado.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Opciones.filtroEstados)
        spFiltroPrioridad.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Opciones.filtroPrioridades)
        spFiltroCategoria.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Opciones.filtroCategorias)
        spOrden.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Opciones.ordenes)

        // Un solo listener para los 4 spinners: cada vez que cambian, se vuelve a cargar la lista
        val listenerSpinner = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                cargarTareas()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
        spFiltroEstado.onItemSelectedListener = listenerSpinner
        spFiltroPrioridad.onItemSelectedListener = listenerSpinner
        spFiltroCategoria.onItemSelectedListener = listenerSpinner
        spOrden.onItemSelectedListener = listenerSpinner

        // Cada vez que se escribe en el buscador, se vuelve a cargar la lista
        etBuscar.doOnTextChanged { _, _, _, _ ->
            cargarTareas()
        }

        btnNuevaTarea.setOnClickListener {
            val intent = Intent(this, TaskFormActivity::class.java)
            intent.putExtra("userId", userId)
            startActivity(intent)
        }

        lvTareas.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, TaskFormActivity::class.java)
            intent.putExtra("userId", userId)
            intent.putExtra("taskId", tareas[position].id)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != -1) {
            cargarTareas()
        }
    }

    private fun cargarTareas() {
        val texto = etBuscar.text.toString().trim()
        val estado = spFiltroEstado.selectedItem.toString()
        val prioridad = spFiltroPrioridad.selectedItem.toString()
        val categoria = spFiltroCategoria.selectedItem.toString()
        val orden = spOrden.selectedItem.toString()

        lifecycleScope.launch {
            tareas = repo.buscar(userId, texto, estado, prioridad, categoria, orden)
            val textos = tareas.map {
                var linea = "${it.titulo}\n${it.categoria} · ${it.prioridad} · ${it.estado}"
                if (it.urgente) {
                    linea = linea + " · URGENTE"
                }
                linea
            }
            lvTareas.adapter = ArrayAdapter(this@TaskListActivity, android.R.layout.simple_list_item_1, textos)

            if (tareas.isEmpty()) {
                tvVacio.visibility = View.VISIBLE
            } else {
                tvVacio.visibility = View.GONE
            }
        }
    }
}

// Actualizacion 5 de Marisol