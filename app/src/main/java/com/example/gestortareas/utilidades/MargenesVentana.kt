package com.example.gestortareas.utilidades

import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Deja la pantalla respetando la barra de estado, la de navegación y el teclado.
// Cuando sale el teclado, la pantalla se acorta, y así se puede desplazar
// hasta el campo que se está escribiendo
fun View.ajustarAMargenesYTeclado() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { vista, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val teclado = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom

        val parametros = vista.layoutParams as ViewGroup.MarginLayoutParams
        parametros.bottomMargin = teclado
        vista.layoutParams = parametros

        // Con el teclado abierto, la barra de navegación queda tapada por él: no se suma
        val abajo = if (teclado > 0) 0 else barras.bottom
        vista.setPadding(barras.left, barras.top, barras.right, abajo)
        insets
    }
}