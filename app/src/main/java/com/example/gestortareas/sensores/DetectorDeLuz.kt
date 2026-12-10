package com.example.gestortareas.sensores

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class DetectorDeLuz(
    context: Context,
    private val alHaberPocaLuz: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    // Es null si el dispositivo no tiene sensor de luz (en ese caso no pasa nada)
    private val sensorLuz: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    private var avisado = false

    fun iniciar() {
        sensorLuz?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun detener() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val lux = event?.values?.get(0) ?: return
        if (lux < LUX_OSCURO && !avisado) {
            avisado = true
            alHaberPocaLuz()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se necesita
    }

    companion object {
        private const val LUX_OSCURO = 10f
    }
}