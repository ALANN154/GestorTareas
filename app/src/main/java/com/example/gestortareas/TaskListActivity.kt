package com.example.gestortareas

import com.example.gestortareas.data.PreferencesManager
import com.example.gestortareas.sensores.DetectorDeLuz
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.first
import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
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
    private var jobCarga: Job? = null

    private lateinit var prefs: PreferencesManager
    private lateinit var detectorDeLuz: DetectorDeLuz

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
        val nombre = intent.getStringExtra("nombre") ?: ""

        if (userId == -1) {
            finish()
            return
        }

        repo = TaskRepository(AppDatabase.getInstance(this).taskDao())
        prefs = PreferencesManager(this)
        detectorDeLuz = DetectorDeLuz(this) { sugerirModoOscuro() }

        val tvBienvenida = findViewById<TextView>(R.id.tvBienvenida)
        lvTareas = findViewById(R.id.lvTareas)
        tvVacio = findViewById(R.id.tvVacio)
        etBuscar = findViewById(R.id.etBuscar)
        spFiltroEstado = findViewById(R.id.spFiltroEstado)
        spFiltroPrioridad = findViewById(R.id.spFiltroPrioridad)
        spFiltroCategoria = findViewById(R.id.spFiltroCategoria)
        spOrden = findViewById(R.id.spOrden)
        val btnNuevaTarea = findViewById<Button>(R.id.btnNuevaTarea)
        val btnConfiguracion = findViewById<Button>(R.id.btnConfiguracion)

        tvBienvenida.text = getString(R.string.tareas_de, nombre)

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

        btnConfiguracion.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        lvTareas.setOnItemClickListener { _, _, position, _ ->
            val tarea = tareas.getOrNull(position)
            if (tarea != null) {
                val intent = Intent(this, TaskFormActivity::class.java)
                intent.putExtra("userId", userId)
                intent.putExtra("taskId", tarea.id)
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != -1) {
            cargarTareas()
            detectorDeLuz.iniciar()
        }
    }

    override fun onPause() {
        super.onPause()
        if (userId != -1) {
            detectorDeLuz.detener()
        }
    }

    // Si hay poca luz y el modo oscuro está apagado, se sugiere activarlo
    private fun sugerirModoOscuro() {
        lifecycleScope.launch {
            if (!prefs.modoOscuro.first()) {
                Snackbar.make(findViewById(R.id.main), R.string.poca_luz_sugerencia, Snackbar.LENGTH_LONG)
                    .setDuration(8000)
                    .setAction(R.string.activar) {
                        lifecycleScope.launch { prefs.guardarModoOscuro(true) }
                    }
                    .show()
            }
        }
    }

    private fun cargarTareas() {
        val texto = etBuscar.text.toString().trim()
        val estado = spFiltroEstado.selectedItem.toString()
        val prioridad = spFiltroPrioridad.selectedItem.toString()
        val categoria = spFiltroCategoria.selectedItem.toString()
        val orden = spOrden.selectedItem.toString()

        val hayFiltros = texto.isNotEmpty() ||
                spFiltroEstado.selectedItemPosition != 0 ||
                spFiltroPrioridad.selectedItemPosition != 0 ||
                spFiltroCategoria.selectedItemPosition != 0

        // Si todavía hay una carga en marcha, se cancela para que no pise a la nueva
        jobCarga?.cancel()
        jobCarga = lifecycleScope.launch {
            try {
                tareas = repo.buscar(userId, texto, estado, prioridad, categoria, orden)
                mostrarTareas(hayFiltros)
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                Log.e("Tareas", "Error al cargar las tareas", e)
                tareas = emptyList()
                lvTareas.adapter = null
                tvVacio.text = getString(R.string.error_cargar_tareas)
                tvVacio.visibility = View.VISIBLE
            }
        }
    }

    private fun mostrarTareas(hayFiltros: Boolean) {
        val textos = tareas.map {
            var linea = "${it.titulo}\n${it.categoria} · ${it.prioridad} · ${it.estado}"
            if (it.urgente) {
                linea = linea + " · " + getString(R.string.urgente).uppercase()
            }
            linea
        }
        lvTareas.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, textos)

        if (tareas.isEmpty()) {
            if (hayFiltros) {
                tvVacio.text = getString(R.string.sin_resultados)
            } else {
                tvVacio.text = getString(R.string.sin_tareas_aun)
            }
            tvVacio.visibility = View.VISIBLE
        } else {
            tvVacio.visibility = View.GONE
        }
    }
}