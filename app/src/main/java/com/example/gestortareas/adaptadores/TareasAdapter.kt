package com.example.gestortareas.adaptadores

import android.content.res.ColorStateList
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gestortareas.R
import com.example.gestortareas.data.TaskEntity
import com.google.android.material.chip.Chip

// Dibuja cada tarea como una tarjeta. No sabe nada de la base de datos:
// avisa a la pantalla (con alTocar y alCompletar) y ella decide qué hacer
class TareasAdapter(
    private val alTocar: (TaskEntity) -> Unit,
    private val alCompletar: (TaskEntity, Boolean) -> Unit
) : ListAdapter<TaskEntity, TareasAdapter.TareaViewHolder>(ComparadorTareas) {

    class TareaViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val franja: View = vista.findViewById(R.id.vPrioridad)
        val titulo: TextView = vista.findViewById(R.id.tvTitulo)
        val descripcion: TextView = vista.findViewById(R.id.tvDescripcion)
        val chipEstado: Chip = vista.findViewById(R.id.chipEstado)
        val chipPrioridad: Chip = vista.findViewById(R.id.chipPrioridad)
        val chipCategoria: Chip = vista.findViewById(R.id.chipCategoria)
        val chipUrgente: Chip = vista.findViewById(R.id.chipUrgente)
        val completada: CheckBox = vista.findViewById(R.id.cbCompletada)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_tarea, parent, false)
        return TareaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = getItem(position)
        val contexto = holder.itemView.context
        val terminada = tarea.estado == "Completada"

        // Título (tachado si ya está terminada) y descripción
        holder.titulo.text = tarea.titulo
        if (terminada) {
            holder.titulo.paintFlags = holder.titulo.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.titulo.paintFlags = holder.titulo.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
        holder.itemView.alpha = if (terminada) 0.7f else 1f

        if (tarea.descripcion.isBlank()) {
            holder.descripcion.visibility = View.GONE
        } else {
            holder.descripcion.text = tarea.descripcion
            holder.descripcion.visibility = View.VISIBLE
        }

        // Franja y etiqueta de prioridad
        val colorPrioridad = ContextCompat.getColor(
            contexto,
            when (tarea.prioridad) {
                "Alta" -> R.color.prioridad_alta
                "Media" -> R.color.prioridad_media
                else -> R.color.prioridad_baja
            }
        )
        holder.franja.setBackgroundColor(colorPrioridad)
        holder.chipPrioridad.text = tarea.prioridad
        holder.chipPrioridad.chipStrokeColor = ColorStateList.valueOf(colorPrioridad)

        // Etiqueta de estado
        val colorFondo = when (tarea.estado) {
            "En progreso" -> R.color.estado_progreso_fondo
            "Completada" -> R.color.estado_completada_fondo
            else -> R.color.estado_pendiente_fondo
        }
        val colorTexto = when (tarea.estado) {
            "En progreso" -> R.color.estado_progreso_texto
            "Completada" -> R.color.estado_completada_texto
            else -> R.color.estado_pendiente_texto
        }
        holder.chipEstado.text = tarea.estado
        holder.chipEstado.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(contexto, colorFondo))
        holder.chipEstado.setTextColor(ContextCompat.getColor(contexto, colorTexto))

        // Categoría y urgente
        holder.chipCategoria.text = tarea.categoria
        holder.chipUrgente.visibility = if (tarea.urgente) View.VISIBLE else View.GONE

        // Casillero de completada: primero se quita el listener para que no se dispare al reciclar
        holder.completada.setOnCheckedChangeListener(null)
        holder.completada.isChecked = terminada
        holder.completada.setOnCheckedChangeListener { _, marcada ->
            alCompletar(tarea, marcada)
        }

        holder.itemView.setOnClickListener { alTocar(tarea) }
    }
}

// Le dice al adaptador qué tareas cambiaron, para animar solo esas
private object ComparadorTareas : DiffUtil.ItemCallback<TaskEntity>() {
    override fun areItemsTheSame(a: TaskEntity, b: TaskEntity): Boolean = a.id == b.id

    override fun areContentsTheSame(a: TaskEntity, b: TaskEntity): Boolean = a == b
}