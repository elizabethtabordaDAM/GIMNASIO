package com.example.gimnasio.sensors

import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Convierte las lecturas del acelerómetro (SensorReading) en un evento "agitación".
 *
 * Una agitación = la magnitud de la aceleración se aleja de la gravedad (9.81 m/s²)
 * más que UMBRAL, al menos GOLPES_REQUERIDOS veces dentro de VENTANA_MS.
 * Así un golpe suelto o un movimiento al caminar no disparan la acción.
 *
 * El ciclo de vida del sensor lo maneja rememberSensorReading (ON_START / ON_STOP).
 */
private const val UMBRAL = 5f              // m/s² de diferencia respecto a la gravedad
private const val GOLPES_REQUERIDOS = 2
private const val VENTANA_MS = 1000L
private const val SEPARACION_MIN_MS = 120L // evita contar el mismo golpe dos veces

private class EstadoAgitacion {
    val golpes = ArrayDeque<Long>()
    var ultimoGolpe = 0L
}

@Composable
fun DetectorAgitacion(
    reading: SensorReading,
    habilitado: Boolean,
    onAgitacion: () -> Unit
) {
    val habilitadoActual by rememberUpdatedState(habilitado)
    val accionActual by rememberUpdatedState(onAgitacion)
    val estado = remember { EstadoAgitacion() }

    LaunchedEffect(reading.values) {
        val v = reading.values
        if (v.size < 3 || !habilitadoActual) return@LaunchedEffect

        val magnitud = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
        val fuerza = abs(magnitud - SensorManager.GRAVITY_EARTH)
        if (fuerza < UMBRAL) return@LaunchedEffect

        val ahora = SystemClock.elapsedRealtime()
        if (ahora - estado.ultimoGolpe < SEPARACION_MIN_MS) return@LaunchedEffect
        estado.ultimoGolpe = ahora

        estado.golpes.addLast(ahora)
        while (estado.golpes.isNotEmpty() && ahora - estado.golpes.first() > VENTANA_MS) {
            estado.golpes.removeFirst()
        }
        if (estado.golpes.size >= GOLPES_REQUERIDOS) {
            estado.golpes.clear()
            accionActual()
        }
    }
}