package com.example.gimnasio.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.hardware.Sensor
import android.os.SystemClock
import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gimnasio.sensors.DetectorAgitacion
import com.example.gimnasio.sensors.rememberSensorReading
import com.example.gimnasio.util.AlertaDescanso
import kotlinx.coroutines.delay

private enum class EstadoDescanso { ESPERA, CORRIENDO, TERMINADO }

/**
 * Temporizador de descanso entre series que se inicia agitando el teléfono
 * (acelerómetro). Al terminar emite sonido + vibración.
 *
 * Si el dispositivo no tiene acelerómetro se muestra un aviso y el botón manual
 * sigue permitiendo usar el temporizador.
 */
@Composable
fun TemporizadorDescansoCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lectura = rememberSensorReading(Sensor.TYPE_ACCELEROMETER)

    // Mantiene la pantalla encendida mientras estás en tu rutina del día
    DisposableEffect(Unit) {
        val activity = context.findActivity()
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var duracion by rememberSaveable { mutableIntStateOf(60) }
    var estado by rememberSaveable { mutableStateOf(EstadoDescanso.ESPERA) }
    var restante by rememberSaveable { mutableIntStateOf(0) }

    fun iniciar() {
        restante = duracion
        estado = EstadoDescanso.CORRIENDO
    }

    fun cancelar() {
        estado = EstadoDescanso.ESPERA
        restante = 0
    }

    // Comportamiento útil: agitar el celular arranca el descanso.
    DetectorAgitacion(
        reading = lectura,
        habilitado = lectura.available && estado != EstadoDescanso.CORRIENDO,
        onAgitacion = { iniciar() }
    )

    // Cuenta regresiva basada en el reloj del sistema (no se desfasa).
    LaunchedEffect(estado) {
        if (estado != EstadoDescanso.CORRIENDO) return@LaunchedEffect
        val fin = SystemClock.elapsedRealtime() + restante * 1000L
        while (true) {
            val msFaltan = fin - SystemClock.elapsedRealtime()
            if (msFaltan <= 0) break
            restante = ((msFaltan + 999) / 1000).toInt()
            delay(200)
        }
        restante = 0
        estado = EstadoDescanso.TERMINADO
        AlertaDescanso.emitir(context)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Descanso entre series",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    !lectura.available ->
                        "Este dispositivo no tiene acelerómetro. Usa el botón para iniciar el descanso."
                    estado == EstadoDescanso.CORRIENDO -> "Descansa y respira..."
                    estado == EstadoDescanso.TERMINADO -> "¡Descanso terminado! Agita de nuevo para otra serie."
                    else -> "Agita el celular para iniciar el descanso."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = when (estado) {
                    EstadoDescanso.CORRIENDO -> formatoTiempo(restante)
                    EstadoDescanso.TERMINADO -> "00:00"
                    EstadoDescanso.ESPERA -> formatoTiempo(duracion)
                },
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = if (estado == EstadoDescanso.CORRIENDO)
                    MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(8.dp))

            if (estado != EstadoDescanso.CORRIENDO) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 60, 90).forEach { segundos ->
                        FilterChip(
                            selected = duracion == segundos,
                            onClick = { duracion = segundos },
                            label = { Text("${segundos}s") }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            if (estado == EstadoDescanso.CORRIENDO) {
                OutlinedButton(onClick = { cancelar() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancelar descanso")
                }
            } else {
                Button(onClick = { iniciar() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Iniciar descanso")
                }
            }
        }
    }
}

private fun formatoTiempo(segundos: Int): String =
    "%02d:%02d".format(segundos / 60, segundos % 60)

private fun Context.findActivity(): Activity? {
    var contexto = this
    while (contexto is ContextWrapper) {
        if (contexto is Activity) return contexto
        contexto = contexto.baseContext
    }
    return null
}